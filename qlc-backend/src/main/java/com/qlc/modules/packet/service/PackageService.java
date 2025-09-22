package com.qlc.modules.packet.service;


import com.qlc.general.enums.*;
import com.qlc.general.exception.CustomException;
import com.qlc.general.utils.GenericSpecification;
import com.qlc.general.utils.ReferenceResolver;
import com.qlc.infrastructure.service.BarcodeGenerator;
import com.qlc.infrastructure.service.PdfService;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.client.service.ClientDetailsService;
import com.qlc.modules.packet.dto.request.*;
import com.qlc.modules.packet.dto.response.*;
import com.qlc.modules.packet.mapper.PackageMapper;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.repository.CustomPackageRepository;
import com.qlc.modules.packet.repository.PackageRepository;
import com.qlc.modules.payment.service.PaymentService;
import com.qlc.modules.shared.dto.request.VerifyOtpRequest;
import com.qlc.modules.shared.event.OtpRequestEvent;
import com.qlc.modules.shared.service.DriverService;
import com.qlc.modules.shared.service.OtpService;
import com.qlc.modules.shared.service.security.BlockService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.apache.coyote.BadRequestException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.qlc.general.utils.PublicFunctions.getMessage;
import static com.qlc.general.utils.PublicFunctions.safeString;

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
    private final DriverService driverService;
    private final PaymentService paymentService;
    private final ReferenceResolver referenceResolver;

    public PackageService(PackageRepository packageRepository, ClientDetailsService clientService,
                          PackageMapper packageMapper,
                          CustomPackageRepository customPackageRepository,
                          PackagePreparationService packagePreparationService,
                          BarcodeGenerator barcodeGenerator,
                          PackageFactory packageFactory,
                          OtpService otpService,
                          BlockService blockService,
                          PackageHistoryService historyService, PdfService pdfService,
                          ApplicationEventPublisher eventPublisher, DriverService driverService, PaymentService paymentService, ReferenceResolver referenceResolver) {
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

        this.driverService = driverService;
        this.paymentService = paymentService;
        this.referenceResolver = referenceResolver;
    }

    /// ////////////////////////////////////////////////////////////////////////
    public PackageBillDTO CheckPackageBill(CheckPackageBillRequest request, Client client) throws BadRequestException {
        PackageContext context = packagePreparationService.prepareContext(request);
        return context.getBill();
    }


    public PackageBillDTO simulate(SimulateCreatePackage request, Client client) throws BadRequestException {
        PackageContext context = packagePreparationService.prepareContext(request);
        return context.getBill();
    }


    @Transactional
    public Map<String, Long> createPackage(CreatePackageRequest request, Client sender) throws BadRequestException {

        Client receiver = clientService.findByPhoneNumberAcceptNull(request.getReceiverMobile());
        if (request.getSenderMobile().equals(request.getReceiverMobile())) {
            throw new BadRequestException(getMessage("cannot_send_package_to_your_mobile"));

        }
        String trackingNumber = barcodeGenerator.generateTrackingNumber();
        String barcodePath = barcodeGenerator.generateBarcodeImage(trackingNumber);

        PackageContext context = packagePreparationService.prepareContext(request);

        PackageEntity pkg = packageFactory.createFromRequest(request, sender, receiver, trackingNumber, barcodePath, context);
        if(request.getDeliveryType().equals(DeliveryType.DOOR_TO_DOOR.name()) ||
                request.getDeliveryType().equals(DeliveryType.SENDER_TO_DOOR.name())){
            pkg.setAssignedDriver(driverService.getClosestDriver(
                    request.getOriginGovernorateId(),
                    request.getOriginCityId(),
                    request.getPickupLatitude(),
                    request.getPickupLongitude()
                    ));
        }

        packageRepository.save(pkg);

        eventPublisher.publishEvent(new OtpRequestEvent(
                this, request.getSenderMobile(),sender.getId(), UserType.CLIENT,sender.getDeviceFingerprint()
                , OtpType.PACKAGE_CONFIRMATION, getMessage("otp.sent"),
                false, pkg.getId(), OTPRelatedType.PACKAGE
        ));
//        otpService.sendOtp(request.getSenderMobile(),sender.getId(), UserType.CLIENT,sender.getDeviceFingerprint(), OtpType.PACKAGE_CONFIRMATION, pkg.getId(), "");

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

        // Status validation
        if (pkg.getDeliveryStatus() != DeliveryStatus.PENDING) {
            throw new IllegalStateException(getMessage("package_not_editable"));
        }

        PackageContext context = packagePreparationService.prepareContext(request);
        if(request.getDeliveryType().equals(DeliveryType.DOOR_TO_DOOR.name()) ||
                request.getDeliveryType().equals(DeliveryType.SENDER_TO_DOOR.name())){
            pkg.setAssignedDriver(driverService.getClosestDriver(
                    request.getOriginGovernorateId(),
                    request.getOriginCityId(),
                    request.getPickupLatitude(),
                    request.getPickupLongitude()
            ));
        }

        packageRepository.save(packageFactory.updateFromRequest(request, sender, receiver, context, pkg));

        eventPublisher.publishEvent(new OtpRequestEvent(
                this, request.getSenderMobile(),sender.getId(), UserType.CLIENT,sender.getDeviceFingerprint()
                , OtpType.PACKAGE_CONFIRMATION, getMessage("otp.sent"),
                false, packageId, OTPRelatedType.PACKAGE
        ));

//        otpService.sendOtp(request.getSenderMobile(),sender.getId(), UserType.CLIENT
//        ,sender.getDeviceFingerprint(), OtpType.PACKAGE_CONFIRMATION, pkg.getId(), "");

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

    }

    public PackageDTO viewPackage(Client client, Long packageId) {

        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        // Ownership validation
        if (!pkg.getSender().getId().equals(client.getId()) &&
                (pkg.getReceiverId() == null ||!pkg.getReceiverId().equals(client.getId()))) {
            throw new AccessDeniedException(getMessage("client_not_owner_of_package"));
        }

        return packageMapper.toDto(pkg);
    }

    @Transactional
    protected void verifyOtpAndActivate(String code, String fingerprint, PackageEntity pkg) throws BadRequestException {
        otpService.verifyOtp(pkg.getSenderMobile(), code, OTPRelatedType.PACKAGE, pkg.getId(), fingerprint);

        pkg.setSenderVerified(true);
        PackageEntity savedPkg = packageRepository.save(pkg);


//        PaymentResult result = paymentService.processPayment(
//                PaymentRequest.builder()
//                        .packageId(pkg.getId())
//                        .paymentMethod(savedPkg.getPaymentMethod())
//                        .build());
//
//        if(result.isSuccessful()){
//            savedPkg.setPaymentStatus(PaymentStatus.PAID);
//            packageRepository.save(savedPkg);
//        }
//        else {
//            // shuold be added in the laravel backend if needed
////            savedPkg.setPaymentStatus(PaymentStatus.FAILED);
////            packageRepository.save(savedPkg);
//            throw new CustomException(getMessage(result.getErrorCode()));
//        }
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
        if (!pkg.getSender().getId().equals(client.getId()) &&
                (pkg.getReceiverId() == null ||!pkg.getReceiverId().equals(client.getId()))) {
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

        Map<String, String> placeholders = new HashMap<>(Map.of(
                "title", getMessage("details_receipt"),
                "senderLabel", getMessage("sender_name"),
                "senderName", data.getSenderFullName(),
                "senderPhoneLabel", getMessage("phone"),
                "senderPhone", data.getSenderMobile(),
                "senderAddressLabel", getMessage("address"),
                "senderAddress", data.getSenderAddress(),
                "receiverLabel", getMessage("receiver_name"),
                "receiverName", data.getReceiverFullName(),
                "receiverPhoneLabel", getMessage("phone")
        ));
        Map<String, String> extra = Map.of(
                "receiverPhone", data.getReceiverMobile(),
                "receiverAddressLabel", getMessage("address"),
                "receiverAddress", data.getReceiverAddress(),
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

    public void markPackageAsPaid(Long packageId) {
        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        pkg.setPaymentStatus(PaymentStatus.PAID);
        packageRepository.save(pkg);
    }
}
