package com.qlc.modules.packet.service;


import com.qlc.general.enums.*;
import com.qlc.general.exception.CustomException;
import com.qlc.general.utils.GenericSpecification;
import com.qlc.general.utils.ReferenceResolver;
import com.qlc.infrastructure.service.BarcodeGenerator;
import com.qlc.infrastructure.service.CurrencyConverter;
import com.qlc.infrastructure.service.PdfService;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.client.model.ClientStatus;
import com.qlc.modules.client.service.ClientDetailsService;
import com.qlc.modules.packet.dto.request.*;
import com.qlc.modules.packet.dto.response.*;
import com.qlc.modules.packet.mapper.PackageMapper;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.repository.CustomPackageRepository;
import com.qlc.modules.packet.repository.PackageRepository;
import com.qlc.modules.payment.dto.request.PaymentRequest;
import com.qlc.modules.payment.dto.response.PaymentResponse;
import com.qlc.modules.payment.dto.response.PaymentResult;
import com.qlc.modules.payment.model.PaymentMethod;
import com.qlc.modules.payment.model.Transaction;
import com.qlc.modules.payment.service.PaymentService;
import com.qlc.modules.payment.service.TransactionService;
import com.qlc.modules.shared.dto.request.VerifyOtpRequest;
import com.qlc.modules.shared.event.OtpRequestEvent;
import com.qlc.modules.shared.service.OtpService;
import com.qlc.modules.shared.service.security.BlockService;
import com.qlc.modules.warehouse.dto.response.RouteStep;
import com.qlc.modules.warehouse.model.Warehouse;
import com.qlc.modules.warehouse.service.RoutePlannerService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.apache.coyote.BadRequestException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.qlc.general.utils.PublicFunctions.*;

@Service
public class PackageService {

    private final PackageRepository packageRepository;
    private final ClientDetailsService clientService;
    private final PackageMapper packageMapper;
    private final CustomPackageRepository customPackageRepository;
    private final PackagePreparationService packagePreparationService;
    private final BarcodeGenerator barcodeGenerator;
    private final PackageFactory packageFactory;
    private final OtpService otpService;
    private final BlockService blockService;
    private final PackageHistoryService historyService;
    private final PdfService pdfService;
    private final ApplicationEventPublisher eventPublisher;
    private final PaymentService paymentService;
    private final TransactionService transactionService;
    private final ReferenceResolver referenceResolver;
    private final RoutePlannerService routePlannerService;

    public PackageService(PackageRepository packageRepository, ClientDetailsService clientService,
                          PackageMapper packageMapper,
                          CustomPackageRepository customPackageRepository,
                          PackagePreparationService packagePreparationService,
                          BarcodeGenerator barcodeGenerator,
                          PackageFactory packageFactory,
                          OtpService otpService,
                          BlockService blockService,
                          PackageHistoryService historyService, PdfService pdfService, PaymentService paymentService,
                          TransactionService transactionService,
                          ApplicationEventPublisher eventPublisher,
                          ReferenceResolver referenceResolver, RoutePlannerService routePlannerService) {
        this.packageRepository = packageRepository;
        this.clientService = clientService;
        this.packageMapper = packageMapper;
        this.customPackageRepository = customPackageRepository;
        this.packagePreparationService = packagePreparationService;
        this.barcodeGenerator = barcodeGenerator;
        this.packageFactory = packageFactory;
        this.otpService = otpService;
        this.blockService = blockService;
        this.historyService = historyService;
        this.pdfService = pdfService;
        this.eventPublisher = eventPublisher;
        this.paymentService = paymentService;
        this.transactionService = transactionService;
        this.referenceResolver = referenceResolver;


        this.routePlannerService = routePlannerService;
    }

    /// ////////////////////////////////////////////////////////////////////////
    public PackageBillDTO CheckPackageBill(CheckPackageBillRequest request, Client client) throws BadRequestException {
        PackageContext context = packagePreparationService.prepareContext(request);
        return context.getBill();
    }



    @Transactional
    public Map<String, Long> createPackage(CreatePackageRequest request, Client sender) throws BadRequestException {

        Client receiver = clientService.findByPhoneNumberAcceptNull(request.getReceiverMobile());
        if (request.getSenderMobile().equals(request.getReceiverMobile())) {
            throw new BadRequestException(getMessage("cannot_send_package_to_your_mobile"));
        }
        if(sender.getPhoneNumber().equals(request.getReceiverMobile()))
        {
            throw new BadRequestException(getMessage("cannot_send_package_to_your_self"));
        }


        PackageContext context = packagePreparationService.prepareContext(request);
        Warehouse destinationWarehouse = referenceResolver.resolve(Warehouse.class, request.getDestinationWarehouseId());
        String prefix = destinationWarehouse.getCode();
        String trackingNumber = barcodeGenerator.generateTrackingNumber(prefix);
        String barcodePath = barcodeGenerator.generateBarcodeImage(trackingNumber);


        PackageEntity pkg = packageFactory.createFromRequest(request, sender, receiver, trackingNumber, barcodePath, context);

        List<RouteStep> expectedRoute = routePlannerService.buildRoute(
                pkg.getOriginWarehouse(),
                pkg.getDestinationWarehouse()
        );

        pkg.setExpectedRouteJson(toJson(expectedRoute));


        packageRepository.save(pkg);

        eventPublisher.publishEvent(new OtpRequestEvent(
                this, request.getSenderMobile(),sender.getId(), UserType.CLIENT,sender.getDeviceFingerprint()
                , OtpType.PACKAGE_CONFIRMATION, getMessage("otp.sent"),
                false, pkg.getId(), OTPRelatedType.PACKAGE
        ));

        return Map.of("id", pkg.getId());
    }


    @Transactional
    public PackageDTO updatePackageByClient(Long packageId, CreatePackageRequest request, Client sender) throws BadRequestException {

        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        if (!pkg.getSender().getId().equals(sender.getId())) {
            throw new AccessDeniedException(getMessage("client_not_owner_of_package"));
        }

        Client receiver = clientService.findByPhoneNumberAcceptNull(request.getReceiverMobile());
        if (request.getSenderMobile().equals(request.getReceiverMobile())) {
            throw new BadRequestException(getMessage("cannot_send_package_to_your_mobile"));
        }
        if(sender.getPhoneNumber().equals(request.getReceiverMobile()))
        {
            throw new BadRequestException(getMessage("cannot_send_package_to_your_self"));
        }

        // Status validation
        if (pkg.getDeliveryStatus() != DeliveryStatus.PENDING) {
            throw new IllegalStateException(getMessage("package_not_editable"));
        }

        PackageContext context = packagePreparationService.prepareContext(request);


        Warehouse newDestinationWarehouse = referenceResolver.resolve(Warehouse.class, request.getDestinationWarehouseId());
        if (!pkg.getDestinationWarehouse().getId().equals(newDestinationWarehouse.getId())) {
            // Generate new tracking number + barcode
            String prefix = newDestinationWarehouse.getCode();
            String newTrackingNumber = barcodeGenerator.generateTrackingNumber(prefix);
            String newBarcodePath = barcodeGenerator.generateBarcodeImage(newTrackingNumber);

            pkg.setTrackingNumber(newTrackingNumber);
            pkg.setBarcodeImagePath(newBarcodePath);
        }


        List<RouteStep> expectedRoute = routePlannerService.buildRoute(
                pkg.getOriginWarehouse(),
                pkg.getDestinationWarehouse()
        );

        pkg.setExpectedRouteJson(toJson(expectedRoute));


        packageRepository.save(packageFactory.updateFromRequest(request, sender, receiver, context, pkg));

        eventPublisher.publishEvent(new OtpRequestEvent(
                this, request.getSenderMobile(),sender.getId(), UserType.CLIENT,sender.getDeviceFingerprint()
                , OtpType.PACKAGE_CONFIRMATION, getMessage("otp.sent"),
                false, packageId, OTPRelatedType.PACKAGE
        ));

        return packageMapper.toDto(pkg);
    }



    public void verifyPackageOtp(VerifyOtpRequest request, Client client, Long packageId) throws BadRequestException {

        blockService.checkBlocked(BlockedScope.DEVICE_FINGERPRINT,client.getDeviceFingerprint());
        blockService.checkBlocked(BlockedScope.NATIONAL_ID, client.getNationalId());


        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        // Ownership validation
        if (!pkg.getSender().getId().equals(client.getId())) {
            throw new AccessDeniedException(getMessage("client_not_owner_of_package"));
        }

        if (pkg.getSenderVerified()) {
            throw new AccessDeniedException(getMessage("package_already_verified"));
        }
        verifyOtpAndActivate(request.getCode(), client.getDeviceFingerprint(),pkg);

        client.setStatus(ClientStatus.ACTIVE);
        clientService.save(client);
    }

    public PackageDTO viewPackage(Client client, Long packageId) {

        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        // Ownership validation
        boolean isReceiver = pkg.getReceiverId() != null && pkg.getReceiverId().equals(client.getId());
        if (!pkg.getSender().getId().equals(client.getId()) &&
                !isReceiver) {
            throw new AccessDeniedException(getMessage("client_not_owner_of_package"));
        }

        return packageMapper.toDto(pkg);
    }

    @Transactional
    protected void verifyOtpAndActivate(String code, String fingerprint, PackageEntity pkg) throws BadRequestException {
        otpService.verifyOtp(pkg.getSenderMobile(), code, OTPRelatedType.PACKAGE, pkg.getId(), fingerprint);

        pkg.setSenderVerified(true);
        packageRepository.save(pkg);

    }


    public void resendPackageOtp(Client client, Long packageId) {

        blockService.checkBlocked(BlockedScope.DEVICE_FINGERPRINT,client.getDeviceFingerprint());
        blockService.checkBlocked(BlockedScope.NATIONAL_ID, client.getNationalId());


        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        // Ownership validation
        if (!pkg.getSender().getId().equals(client.getId())) {
            throw new AccessDeniedException(getMessage("client_not_owner_of_package"));
        }
        if (pkg.getSenderVerified()) {
            throw new AccessDeniedException(getMessage("package_already_verified"));
        }

        eventPublisher.publishEvent(new OtpRequestEvent(
                this, pkg.getSenderMobile(),client.getId(), UserType.CLIENT,client.getDeviceFingerprint()
                , OtpType.PACKAGE_CONFIRMATION, getMessage("otp.sent"),
                false, packageId, OTPRelatedType.PACKAGE
        ));

//        otpService.sendOtp(pkg.getSenderMobile(), client.getId(), U
//        serType.CLIENT, client.getDeviceFingerprint(), OtpType.PACKAGE_CONFIRMATION, packageId, "");
    }


    public Page<PackageSummaryRecord> getMyPackages(FilterPackagesList filters, Client client, Pageable pageable) {

        String mobile = client.getPhoneNumber();

//        Specification<PackageEntity> sendingSpec = GenericSpecification.equalsIgnoreNull("senderMobile", mobile);
        Specification<PackageEntity> sendingSpec = GenericSpecification.equalsIgnoreNull("sender",client);
//        sendingSpec = sendingSpec.or(idSpec);
        Specification<PackageEntity> receivingSpec = GenericSpecification.equalsIgnoreNull("receiverMobile", mobile);
        Specification<PackageEntity> base = sendingSpec.or(receivingSpec);

        Specification<PackageEntity> extra = null;
        if (filters != null) {
            extra = filters.toSpecification();
        }

        Specification<PackageEntity> spec = (extra != null) ? base.and(extra) : base;

        return customPackageRepository.findSummaries(spec, pageable);

    }

    public Page<PackageSummaryRecord> getMySendingPackages(FilterPackagesList filters, Client client, Pageable pageable) {

        String mobile = client.getPhoneNumber();

//        Specification<PackageEntity> base = GenericSpecification.equalsIgnoreNull("senderMobile",mobile);
        Specification<PackageEntity> base = GenericSpecification.equalsIgnoreNull("sender",client);
//        base = base.or(idSpec);

        Specification<PackageEntity> extra = null;
        if (filters != null) {
            extra = filters.toSpecification();
        }

        Specification<PackageEntity> spec = (extra != null) ? base.and(extra) : base;

        return customPackageRepository.findSummaries(spec, pageable);

    }


    public Page<PackageSummaryRecord> getMyReceivedPackages(FilterPackagesList filters, Client client, Pageable pageable) {

        String mobile = client.getPhoneNumber();

        Specification<PackageEntity> base = GenericSpecification.equalsIgnoreNull("receiverMobile",mobile);
        Specification<PackageEntity> extra = null;
        if (filters != null) {
            extra = filters.toSpecification();
        }

        Specification<PackageEntity> spec = (extra != null) ? base.and(extra) : base;

        return customPackageRepository.findSummaries(spec, pageable);
    }



    public List<PackageHistoryTrackDTO> trackPackage(Client client, Long packageId){
        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        // Ownership validation

        boolean isReceiver = pkg.getReceiverId() != null && pkg.getReceiverId().equals(client.getId());
        if (!pkg.getSender().getId().equals(client.getId()) &&
                !isReceiver) {
            throw new AccessDeniedException(getMessage("client_not_owner_of_package"));
        }


        return historyService.findAllByPackageEntityIdAndEventType(packageId,PackageEvent.LOCATION_STATUS_CHANGE);
    }


    public byte[] generatePackageBillPdf(Long packageId, Client client) throws BadRequestException {
        PackageEntity data = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        boolean isApproved = data.getApprovedBy() != null &&
                data.getDeliveryStatus() != DeliveryStatus.REJECTED &&
                data.getDeliveryStatus() != DeliveryStatus.CANCELLED;

        String price = isApproved ? safeString(data.getActualFee()) : safeString(data.getEstimatedFee());

        String barcodeBase64 = barcodeGenerator.generateBarcodeBase64(data.getTrackingNumber());

        String originAddress = data.getOriginGovernorate().getNameEn()+","+data.getOriginCity().getNameEn()+","+
                data.getOriginGovernorate().getNameAr()+","+
                data.getOriginCity().getNameAr();

        String destinationAddress = data.getDestinationGovernorate().getNameEn()+","+data.getDestinationCity().getNameEn()+","+
                data.getDestinationGovernorate().getNameAr()+","+
                data.getDestinationCity().getNameAr();


        Map<String, String> placeholders = new HashMap<>(Map.of(
                "title", getMessage("details_receipt"),
                "senderLabel", getMessage("sender_name"),
                "senderName", data.getSenderFullName(),
                "senderPhoneLabel", getMessage("phone"),
                "senderPhone", data.getSenderMobile(),
                "senderAddressLabel", getMessage("address"),
                "senderAddress", originAddress,
                "receiverLabel", getMessage("receiver_name"),
                "receiverName", data.getReceiverFullName(),
                "receiverPhoneLabel", getMessage("phone")
        ));
        Map<String, String> extra = Map.of(
                "receiverPhone", data.getReceiverMobile(),
                "receiverAddressLabel", getMessage("address"),
                "receiverAddress", destinationAddress,
                "priceLabel", getMessage("price"),
                "price", price,
                "trackingLabel", getMessage("track_id"),
                "tracking", data.getTrackingNumber(),
                "statusLabel", getMessage("status"),
                "status", getMessage(data.getDeliveryStatus().name()),
                "barcodeImage", barcodeBase64
        );
        placeholders.putAll(
                extra
        );
        return pdfService.generatePdf("package-bill.html",placeholders, LocaleContextHolder.getLocale());
    }

    @Transactional
    public PaymentResult processPayment(Long packageId, Client client, PaymentRequest paymentRequest) throws BadRequestException {
        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

//        if (pkg.getDeliveryStatus() != DeliveryStatus.VERIFIED_AND_APPROVED) {
//            throw new CustomException(getMessage("package_not_approved_by_employee"));
//        }

        if (pkg.getPaymentStatus() == PaymentStatus.PAID || pkg.getPaymentStatus() == PaymentStatus.WAITING_CASH_APPROVE) {
            throw new CustomException(getMessage("payment_already_done"));
        }

        PaymentResponsibility currentResponsibility = pkg.getPaymentResponsibility();
        PaymentResponsibility newResponsibility = pkg.getPaymentResponsibility();
        if(!isEmpty(paymentRequest.getPaymentResponsibility()))
            newResponsibility = PaymentResponsibility.valueOf(paymentRequest.getPaymentResponsibility());


        boolean isSender = pkg.getSender().getId().equals(client.getId());
        boolean isReceiver =  false;
        if(pkg.getReceiverId() != null){
            isReceiver = pkg.getReceiverId().equals(client.getId());
        }
        else {
            isReceiver = pkg.getReceiverMobile().equals(client.getPhoneNumber());
        }

        if (isReceiver && currentResponsibility != newResponsibility) {
            throw new AccessDeniedException(getMessage("receiver_cannot_change_responsibility"));
        }

        if (currentResponsibility == PaymentResponsibility.SENDER
                && newResponsibility == PaymentResponsibility.RECEIVER) {

            if (!isSender) {
                throw new AccessDeniedException(getMessage("only_sender_can_assign_to_receiver"));
            }

            pkg.setPaymentResponsibility(PaymentResponsibility.RECEIVER);
            packageRepository.save(pkg);
            return new PaymentResult(false, pkg.getId(), null, getMessage("responsibility_changed_to_receiver"));
        }

        if (currentResponsibility == PaymentResponsibility.RECEIVER
                && newResponsibility == PaymentResponsibility.SENDER) {

            if (!isSender) {
                throw new AccessDeniedException(getMessage("only_sender_can_assign_to_himself"));
            }

            pkg.setPaymentResponsibility(PaymentResponsibility.SENDER);
        }

        if ((newResponsibility == PaymentResponsibility.SENDER && !isSender) ||
                (newResponsibility == PaymentResponsibility.RECEIVER && !isReceiver)) {
            throw new AccessDeniedException(getMessage("client_not_responsible_for_payment"));
        }


        PaymentResponse result = paymentService.handlePaymentByMethod(client.getId(), paymentRequest, pkg);
        Transaction transaction = transactionService.createTransaction(
                pkg,
                client,
                result.getPaymentMethod().getId(),
                pkg.getActualFee(),
                result.getPaymentResult().isSuccessful() ?
                        result.getPaymentMethod().getPaymentType().equals(TransactionType.CASH)?
                                TransactionStatus.AWAITING_APPROVE:TransactionStatus.COMPLETED:TransactionStatus.FAILED,
                result.getPaymentMethod().getPaymentType(),
                result.getTransactionDescription(),
                result.getChosenCurrency()

        );

        pkg.setTransaction(transaction);
        if (!Objects.equals(result.getPaymentMethod(), pkg.getPaymentMethod().getId())) {
            pkg.setPaymentMethod(referenceResolver.resolve(PaymentMethod.class, result.getPaymentMethod().getId()));
        }


        if (result.getPaymentResult().isSuccessful()) {
            pkg.setPaymentStatus(result.getPaymentMethod().getPaymentType().equals(TransactionType.CASH)?PaymentStatus.WAITING_CASH_APPROVE : PaymentStatus.PAID);
            pkg.setPaymentApproval(result.getPaymentMethod().getPaymentType() == TransactionType.CREDIT);

            packageRepository.save(pkg);
        }

        historyService.recordEvent(pkg, PackageEvent.PAYMENT_REQUESTED,
               client.getId(), ActorType.CLIENT.name(), Map.of("clientName", client.getFullName()),
                true, pkg.getSender().getFcmToken());

        return result.getPaymentResult();

    }

    public PricePerDollar getPricePerDollar(Long packageId, Client client) {
        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));


        boolean isReceiver = pkg.getReceiverId() != null && pkg.getReceiverId().equals(client.getId());
        if (!pkg.getSender().getId().equals(client.getId()) &&
                !isReceiver) {
            throw new AccessDeniedException(getMessage("client_not_owner_of_package"));
        }

        double priceInSyp = pkg.getActualFee()!=0?pkg.getActualFee():pkg.getEstimatedFee();
        double priceInDollar = CurrencyConverter.convertSypToUsd(priceInSyp);
        double ratio = CurrencyConverter.getConversionRate();

        return new PricePerDollar(priceInDollar, ratio);
    }

    public PackageDTO viewPackageByTrackingId(Client client, String trackingId) {

        PackageEntity pkg = packageRepository.findByTrackingNumber(trackingId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));


        boolean isReceiver = pkg.getReceiverId() != null && pkg.getReceiverId().equals(client.getId());
        if (!pkg.getSender().getId().equals(client.getId()) &&
                !isReceiver) {
            throw new AccessDeniedException(getMessage("client_not_owner_of_package"));
        }

        return packageMapper.toDto(pkg);
    }


    // To DO, Approve arrival, and approve check payment when payment on account of reciever
    @Transactional
    public PackageDTO approveArrival(Client client, Long packageId){
        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));
        boolean isReceiver = pkg.getReceiverId().equals(client.getId());
        if (!isReceiver) {
            isReceiver = pkg.getReceiverMobile().equals(client.getPhoneNumber());
            if(!isReceiver){
                throw new AccessDeniedException(getMessage("client_not_owner_of_package"));
            }
        }

        if(!pkg.getDeliveryStatus().equals(DeliveryStatus.DELIVERED)){
            throw new CustomException(getMessage("package_not_delivered"));
        }
        pkg.setApprovedArrivalByReceiver(LocalDateTime.now());
        pkg.setDeliveryStatus(DeliveryStatus.DELIVERED_AND_APPROVED);

        historyService.recordEvent(pkg, PackageEvent.DELIVERED_AND_APPROVED,
                client.getId(), ActorType.CLIENT.name(), Map.of("clientName", client.getFullName()),
                true, pkg.getSender().getFcmToken());


        return packageMapper.toDto(packageRepository.save(pkg));
    }
}
