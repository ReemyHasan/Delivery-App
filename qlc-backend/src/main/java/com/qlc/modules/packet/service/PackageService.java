package com.qlc.modules.packet.service;


import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfWriter;
import com.qlc.general.enums.*;
import com.qlc.general.utils.GenericSpecification;
import com.qlc.infrastructure.service.BarcodeGenerator;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.client.repository.ClientRepository;
import com.qlc.modules.client.service.ClientDetailsService;
import com.qlc.modules.packet.dto.request.*;
import com.qlc.modules.packet.dto.response.*;
import com.qlc.modules.packet.mapper.PackageMapper;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.repository.CustomPackageRepository;
import com.qlc.modules.packet.repository.PackageRepository;
import com.qlc.modules.shared.dto.request.VerifyOtpRequest;
import com.qlc.modules.shared.service.OtpService;
import com.qlc.modules.shared.service.security.BlockService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Slf4j
@Service
@RequiredArgsConstructor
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
    private final ClientRepository clientRepository;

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
        packageRepository.save(pkg);

        otpService.sendOtp(request.getSenderMobile(),sender.getId(), UserType.CLIENT,sender.getDeviceFingerprint(), OtpType.PACKAGE_CONFIRMATION, pkg.getId(), "");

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


        packageRepository.save(packageFactory.updateFromRequest(request, sender, receiver, context, pkg));

        otpService.sendOtp(request.getSenderMobile(),sender.getId(), UserType.CLIENT,sender.getDeviceFingerprint(), OtpType.PACKAGE_CONFIRMATION, pkg.getId(), "");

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
        otpService.sendOtp(pkg.getSenderMobile(), client.getId(), UserType.CLIENT, client.getDeviceFingerprint(), OtpType.PACKAGE_CONFIRMATION, packageId, "");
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


    public byte[] preparePackageBill(Long packageId, Client client)  throws BadRequestException{
        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));



        return generatePackageBillPdf(pkg);
    }

    private byte[] generatePackageBillPdf(PackageEntity pkg) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, out);
            document.open();

            // Load a Unicode font
            BaseFont unicode = BaseFont.createFont("src/main/resources/fonts/NotoSans-Regular.ttf",
                    BaseFont.IDENTITY_H,
                    BaseFont.EMBEDDED);
            BaseFont arabicFont = BaseFont.createFont("src/main/resources/fonts/NotoNaskhArabic-Regular.ttf",
                    BaseFont.IDENTITY_H,
                    BaseFont.EMBEDDED);

            Font titleFont = new Font(unicode, 16, Font.BOLD);
            Font headerFont = new Font(unicode, 12, Font.BOLD);
            Font normalFont = new Font(arabicFont, 11);

            // barcode
            if (pkg.getBarcodeImagePath() != null && !pkg.getBarcodeImagePath().isEmpty()) {
                try {
                    Image barcodeImg = Image.getInstance(pkg.getBarcodeImagePath());
                    barcodeImg.scaleToFit(150, 80);
                    barcodeImg.setAlignment(Image.ALIGN_CENTER);
                    document.add(barcodeImg);
                    document.add(Chunk.NEWLINE);
                } catch (Exception imgEx) {
                    // Log it but don't break PDF generation
                    System.err.println("Failed to load barcode image: " + imgEx.getMessage());
                }
            }

            // Title
            Paragraph title = new Paragraph("Details E-Receipt", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(Chunk.NEWLINE);

            // Basic summary info
            document.add(new Paragraph("Sender Name: " + safe(pkg.getSenderFullName()), normalFont));
            document.add(new Paragraph("Phone Number: " + safe(pkg.getSenderMobile()), normalFont));
            document.add(new Paragraph("Email address: " + (pkg.getSender() != null ? safe(pkg.getSender().getEmail()) : ""), normalFont));
            document.add(new Paragraph("Address: " + safe(pkg.getSenderAddress()), normalFont));

            document.add(Chunk.NEWLINE);

            document.add(new Paragraph("Receiver Name: " + safe(pkg.getReceiverFullName()), normalFont));
            document.add(new Paragraph("Phone Number: " + safe(pkg.getReceiverMobile()), normalFont));
            if (pkg.getReceiverId() != null) {
                Client receiver = clientRepository.findById(pkg.getReceiverId())
                        .orElseThrow(() -> new EntityNotFoundException(getMessage("client.not_found")));
                document.add(new Paragraph("Email address: " + safe(receiver.getEmail()), normalFont));
            }
            document.add(new Paragraph("Address: " + safe(pkg.getReceiverAddress()), normalFont));

            document.add(Chunk.NEWLINE);

            document.add(new Paragraph("Expected Cost: " + safe(pkg.getEstimatedFee()), normalFont));
            document.add(new Paragraph("Payment Method: " + (pkg.getPaymentMethod() != null ? safe(pkg.getPaymentMethod().getNameEn()) : ""), normalFont));
            document.add(new Paragraph("Track ID: " + safe(pkg.getTrackingNumber()), normalFont));
            document.add(new Paragraph("Status: " + safe(pkg.getDeliveryStatus()), normalFont));

            document.close();

            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF", e);
        }
    }
    private String safe(Object value) {
        return value == null ? "" : value.toString();
    }

}
