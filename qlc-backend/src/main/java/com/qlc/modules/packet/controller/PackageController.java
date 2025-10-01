package com.qlc.modules.packet.controller;

import com.qlc.general.constants.RouteConstants;
import com.qlc.general.response.ApiResponse;
import com.qlc.general.utils.PaginatedResponse;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.packet.dto.request.CreatePackageRequest;
import com.qlc.modules.packet.dto.request.FilterPackagesList;
import com.qlc.modules.packet.dto.request.CheckPackageBillRequest;
import com.qlc.modules.packet.dto.response.*;
import com.qlc.modules.packet.service.PackageService;
import com.qlc.modules.payment.dto.request.PaymentRequest;
import com.qlc.modules.payment.dto.response.PaymentResult;
import com.qlc.modules.shared.dto.request.VerifyOtpRequest;
import jakarta.validation.Valid;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static com.qlc.general.constants.Constants.DEFAULT_PAGE_SIZE;
import static com.qlc.general.utils.PublicFunctions.*;
import static com.qlc.general.utils.PublicFunctions.getMessage;

@RestController
@Validated
public class PackageController {

    private final PackageService packageService;

    public PackageController(PackageService packageService) {
        this.packageService = packageService;
    }

    @PostMapping(RouteConstants.ClientPackage.CREATE)
    public ResponseEntity<ApiResponse<Map<String, Long>>> createPackage(
            @Valid @RequestBody CreatePackageRequest request,
            @AuthenticationPrincipal Client client) throws BadRequestException {

        Map<String, Long> response = packageService.createPackage(request, client);
        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("please_verify_your_order"), response));

    }


    @PutMapping(RouteConstants.ClientPackage.UPDATE)
    public ResponseEntity<ApiResponse<PackageDTO>> updatePackage(
            @Valid @RequestBody CreatePackageRequest request,
            @PathVariable Long packageId,
            @AuthenticationPrincipal Client client) throws BadRequestException {

        PackageDTO response = packageService.updatePackageByClient(packageId, request, client);
        return ResponseEntity.ok(new ApiResponse<>(true, "", response));

    }


    @PostMapping(RouteConstants.ClientPackage.CHECK_PACKAGE_BILL)
    public ResponseEntity<ApiResponse<PackageBillDTO>> CheckPackageBill(
            @Valid @RequestBody CheckPackageBillRequest request,
            @AuthenticationPrincipal Client client) throws BadRequestException {

        PackageBillDTO response = packageService.CheckPackageBill(request, client);
        return ResponseEntity.ok(new ApiResponse<>(true, "", response));

    }

    @GetMapping(RouteConstants.ClientPackage.SENT_PACKAGES)
    public ResponseEntity<ApiResponse<PaginatedResponse<PackageSummaryRecord>>> sentPackages(
            @ModelAttribute FilterPackagesList request,
            @RequestParam(defaultValue = "0") int page,
            @AuthenticationPrincipal Client client) {

        Pageable pageable = PageRequest.of(page, DEFAULT_PAGE_SIZE, Sort.by("createdAt").descending());


        Page<PackageSummaryRecord> responsePage = packageService.getMySendingPackages(request, client, pageable);

        PaginatedResponse<PackageSummaryRecord> paginatedResponse = new PaginatedResponse<>(
                responsePage.getContent(),
                responsePage.getNumber(),
                responsePage.getSize(),
                responsePage.getTotalElements(),
                responsePage.getTotalPages()
        );

        return ResponseEntity.ok( new ApiResponse<>(true, "", paginatedResponse));

    }


    @GetMapping(RouteConstants.ClientPackage.RECEIVED_PACKAGES)
    public ResponseEntity<ApiResponse<PaginatedResponse<PackageSummaryRecord>>> receivePackages(
            @ModelAttribute FilterPackagesList request,
            @RequestParam(defaultValue = "0") int page,
            @AuthenticationPrincipal Client client)  {

        Pageable pageable = PageRequest.of(page, DEFAULT_PAGE_SIZE, Sort.by("createdAt").descending());


        Page<PackageSummaryRecord> responsePage = packageService.getMyReceivedPackages(request, client, pageable);

        PaginatedResponse<PackageSummaryRecord> paginatedResponse = new PaginatedResponse<>(
                responsePage.getContent(),
                responsePage.getNumber(),
                responsePage.getSize(),
                responsePage.getTotalElements(),
                responsePage.getTotalPages()
        );

        return ResponseEntity.ok( new ApiResponse<>(true, "", paginatedResponse));

    }



    @GetMapping(RouteConstants.ClientPackage.ALL_PACKAGES)
    public ResponseEntity<ApiResponse<PaginatedResponse<PackageSummaryRecord>>> myPackages(
            @ModelAttribute FilterPackagesList request,
            @RequestParam(defaultValue = "0") int page,
            @AuthenticationPrincipal Client client) {

        Pageable pageable = PageRequest.of(page, DEFAULT_PAGE_SIZE, Sort.by("createdAt").descending());


        Page<PackageSummaryRecord> responsePage = packageService.getMyPackages(request, client, pageable);

        PaginatedResponse<PackageSummaryRecord> paginatedResponse = new PaginatedResponse<>(
                responsePage.getContent(),
                responsePage.getNumber(),
                responsePage.getSize(),
                responsePage.getTotalElements(),
                responsePage.getTotalPages()
        );

        return ResponseEntity.ok( new ApiResponse<>(true, "", paginatedResponse));


    }

    @PostMapping(RouteConstants.ClientPackage.VERIFY)
    public ResponseEntity<ApiResponse<Void>> verifyOtp(@PathVariable Long packageId,
                                                               @Valid @RequestBody VerifyOtpRequest request,
                                                       @AuthenticationPrincipal Client client)  throws BadRequestException {



        packageService.verifyPackageOtp(request,client, packageId);

        String message = getMessage("order_placed_successfully");
        return ResponseEntity.ok(new ApiResponse<>(true, message, null));
    }

    @GetMapping(RouteConstants.ClientPackage.VIEW_PACKAGE)
    public ResponseEntity<ApiResponse<PackageDTO>> viewPackage(@PathVariable Long packageId,
                                                               @AuthenticationPrincipal Client client)  {



        PackageDTO packageDTO = packageService.viewPackage(client, packageId);

        String message = getMessage("order_placed_successfully");
        return ResponseEntity.ok(new ApiResponse<>(true, message, packageDTO));
    }

    @GetMapping(RouteConstants.ClientPackage.TRACK_PACKAGE)
    public ResponseEntity<ApiResponse<List<PackageHistoryTrackDTO>>> trackPackage(@PathVariable Long packageId,
                                                                                  @AuthenticationPrincipal Client client) {

        List<PackageHistoryTrackDTO> response = packageService.trackPackage(client, packageId);

        return ResponseEntity.ok(new ApiResponse<>(true,"", response));
    }


    @PostMapping(RouteConstants.ClientPackage.RESEND_CODE)
    public ResponseEntity<ApiResponse<Void>> resendVerificationCode(@PathVariable Long packageId,
//                                            @Valid @RequestBody ResendOtpRequest request,
                                                                    @AuthenticationPrincipal Client client
    )  {


        packageService.resendPackageOtp(client, packageId);

        String message = getMessage("resend_verification_code");


        return ResponseEntity.status(HttpStatus.OK).body(
                new ApiResponse<>(true, message, null)
        );
    }

    @GetMapping(RouteConstants.ClientPackage.DOWNLOAD_RECEIPT_BILL)
    public ResponseEntity<byte[]> downloadReceiptBill(
            @PathVariable Long packageId,
            @AuthenticationPrincipal Client client) throws BadRequestException {

        byte[] response = packageService.generatePackageBillPdf(packageId, client);

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=bill.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(response);

//        return ResponseEntity.ok()
//                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=package-bill-" + packageId + ".pdf")
//                .contentType(MediaType.APPLICATION_PDF)
//                .body(new ByteArrayResource(response));

    }


    @PostMapping(RouteConstants.ClientPackage.PAY)
    public ResponseEntity<ApiResponse<PaymentResult>> payForPackage(
            @AuthenticationPrincipal Client client,
            @PathVariable Long packageId,
            @RequestBody PaymentRequest paymentRequest) throws BadRequestException {
        PaymentResult result = packageService.processPayment(packageId, client,paymentRequest);
        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("payment_success"), result));
    }

    @GetMapping(RouteConstants.ClientPackage.GET_PRICE_PER_DOLLAR)
    public ResponseEntity<ApiResponse<PricePerDollar>> getPricePerDollar(
            @AuthenticationPrincipal Client client,
            @PathVariable Long packageId) throws BadRequestException {
        PricePerDollar result = packageService.getPricePerDollar(packageId, client);
        return ResponseEntity.ok(new ApiResponse<>(true, "", result));
    }


    @GetMapping(RouteConstants.ClientPackage.VIEW_PACKAGE_BY_TRACKING_ID)
    public ResponseEntity<ApiResponse<PackageDTO>> viewPackageByTrackingId(
            @PathVariable String trackingId,
            @AuthenticationPrincipal Client client) {

        PackageDTO packageDTO = packageService.viewPackageByTrackingId(client, trackingId);

        return ResponseEntity.ok(new ApiResponse<>(true, "", packageDTO));
    }

    @PostMapping(RouteConstants.ClientPackage.APPROVE_ARRIVAL)
    public ResponseEntity<ApiResponse<PackageDTO>> approveArrival(
            @AuthenticationPrincipal Client client,
            @PathVariable Long packageId) throws BadRequestException {
        PackageDTO result = packageService.approveArrival(client, packageId);
        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("payment_success"), result));
    }


}
