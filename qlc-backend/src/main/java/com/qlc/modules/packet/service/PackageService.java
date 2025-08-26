package com.qlc.modules.packet.service;


import com.qlc.general.enums.*;
import com.qlc.general.utils.GenericSpecification;
import com.qlc.infrastructure.service.BarcodeGenerator;
import com.qlc.infrastructure.service.JwtService;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.client.service.ClientDetailsService;
import com.qlc.modules.packet.dto.request.*;
import com.qlc.modules.packet.dto.response.PackageBillDTO;
import com.qlc.modules.packet.dto.response.PackageContext;
import com.qlc.modules.packet.dto.response.PackageDTO;
import com.qlc.modules.packet.dto.response.PackageSummaryRecord;
import com.qlc.modules.packet.mapper.PackageMapper;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.repository.CustomPackageRepository;
import com.qlc.modules.packet.repository.PackageRepository;
import com.qlc.modules.shared.dto.request.ResendOtpRequest;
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

import java.util.Map;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Slf4j
@Service
@RequiredArgsConstructor
public class PackageService {

    private final PackageRepository packageRepository;
    private final JwtService jwtService;
    private final ClientDetailsService clientService;
    private final PackageMapper packageMapper;
    private final CustomPackageRepository customPackageRepository;
    private final PackagePreparationService packagePreparationService;
    private final BarcodeGenerator barcodeGenerator;
    private final PackageFactory packageFactory;
    private final OtpService otpService;
    private final BlockService blockService;

    /// ////////////////////////////////////////////////////////////////////////
    public PackageBillDTO CheckPackageBill(CheckPackageBillRequest request, String token) throws BadRequestException {
        PackageContext context = packagePreparationService.prepareContext(request);
        return context.getBill();
    }


    public PackageBillDTO simulate(SimulateCreatePackage request, String token) throws BadRequestException {
        PackageContext context = packagePreparationService.prepareContext(request);
        return context.getBill();
    }


    @Transactional
    public Map<String, Long> createPackage(CreatePackageRequest request, String token) throws BadRequestException {
        // 1- validate sender and receiver
        String senderMobileNumber = jwtService.extractPhoneNumber(token, UserType.CLIENT);
        Long senderID = jwtService.extractID(token, UserType.CLIENT);

        Client sender = clientService.findByID(senderID);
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
    public PackageDTO updatePackageByClient(Long packageId, CreatePackageRequest request, String token) throws BadRequestException {
        Long senderID = jwtService.extractID(token, UserType.CLIENT);

        Client sender = clientService.findByID(senderID);
        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        // Ownership validation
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



    public void verifyPackageOtp(VerifyOtpRequest request, String token, Long packageId) throws BadRequestException {
        Long senderID = jwtService.extractID(token, UserType.CLIENT);

        Client client = clientService.findByID(senderID);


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
        verifyOtpAndActivate(client, request.getCode(), client.getDeviceFingerprint(),pkg);

    }

    public PackageDTO viewPackage(String token, Long packageId) throws BadRequestException {
        Long clientId = jwtService.extractID(token, UserType.CLIENT);

        PackageEntity pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("package_not_found")));

        // Ownership validation
        if (!pkg.getSender().getId().equals(clientId) && !pkg.getReceiverId().equals(clientId) ) {
            throw new AccessDeniedException(getMessage("client_not_owner_of_package"));
        }

        return packageMapper.toDto(pkg);
    }

    @Transactional
    protected void verifyOtpAndActivate(Client client, String code, String fingerprint, PackageEntity pkg) throws BadRequestException {
        otpService.verifyOtp(client.getPhoneNumber(), code, OTPRelatedType.PACKAGE, pkg.getId(), fingerprint);

        pkg.setSenderVerified(true);
        packageRepository.save(pkg);

    }


    public void resendPackageOtp(ResendOtpRequest request, String token, Long packageId) {
        Long senderID = jwtService.extractID(token, UserType.CLIENT);

        Client client = clientService.findByID(senderID);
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
        otpService.sendOtp(client.getPhoneNumber(), client.getId(), UserType.CLIENT, client.getDeviceFingerprint(), OtpType.PACKAGE_CONFIRMATION, packageId, "");
    }


    public Page<PackageSummaryRecord> getMyPackages(FilterPackagesList filters, String token, Pageable pageable) {

        String mobile = jwtService.extractPhoneNumber(token, UserType.CLIENT);

        Specification<PackageEntity> sendingSpec = GenericSpecification.equalsIgnoreNull("senderMobile", mobile);
        Specification<PackageEntity> receivingSpec = GenericSpecification.equalsIgnoreNull("receiverMobile", mobile);
        Specification<PackageEntity> base = sendingSpec.or(receivingSpec);

        Specification<PackageEntity> extra = null;
        if (filters != null) {
            extra = filters.toSpecification();
        }

        Specification<PackageEntity> spec = (extra != null) ? base.and(extra) : base;

        return customPackageRepository.findSummaries(spec, pageable);

    }

    public Page<PackageSummaryRecord> getMySendingPackages(FilterPackagesList filters, String token, Pageable pageable) {

        String mobile = jwtService.extractPhoneNumber(token, UserType.CLIENT);

        Specification<PackageEntity> base = GenericSpecification.equalsIgnoreNull("senderMobile",mobile);
        Specification<PackageEntity> extra = null;
        if (filters != null) {
            extra = filters.toSpecification();
        }

        Specification<PackageEntity> spec = (extra != null) ? base.and(extra) : base;

        return customPackageRepository.findSummaries(spec, pageable);

    }


    public Page<PackageSummaryRecord> getMyReceivedPackages(FilterPackagesList filters, String token, Pageable pageable) {

        String mobile = jwtService.extractPhoneNumber(token, UserType.CLIENT);

        Specification<PackageEntity> base = GenericSpecification.equalsIgnoreNull("receiverMobile",mobile);
        Specification<PackageEntity> extra = null;
        if (filters != null) {
            extra = filters.toSpecification();
        }

        Specification<PackageEntity> spec = (extra != null) ? base.and(extra) : base;

        return customPackageRepository.findSummaries(spec, pageable);
    }
}
