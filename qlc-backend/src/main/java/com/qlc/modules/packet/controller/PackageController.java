package com.qlc.modules.packet.controller;

import com.qlc.general.constants.RouteConstants;
import com.qlc.general.response.ApiResponse;
import com.qlc.general.utils.PaginatedResponse;
import com.qlc.modules.packet.dto.request.CreatePackageRequest;
import com.qlc.modules.packet.dto.request.FilterPackagesList;
import com.qlc.modules.packet.dto.request.CheckPackageBillRequest;
import com.qlc.modules.packet.dto.request.SimulateCreatePackage;
import com.qlc.modules.packet.dto.response.PackageBillDTO;
import com.qlc.modules.packet.dto.response.PackageDTO;
import com.qlc.modules.packet.dto.response.PackageSummaryRecord;
import com.qlc.modules.packet.service.PackageService;
import com.qlc.modules.shared.dto.request.ResendOtpRequest;
import com.qlc.modules.shared.dto.request.VerifyOtpRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static com.qlc.general.constants.Constants.DEFAULT_PAGE_SIZE;
import static com.qlc.general.utils.PublicFunctions.*;

@RestController
@RequiredArgsConstructor
@Validated
public class PackageController {

    private final PackageService packageService;

    @PostMapping(RouteConstants.ClientPackage.CREATE)
    public ResponseEntity<ApiResponse<Map<String, Long>>> createPackage(
            @Valid @RequestBody CreatePackageRequest request,
            @RequestHeader("Authorization") String authHeader) throws BadRequestException {

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            Map<String, Long> response = packageService.createPackage(request, token);
            return ResponseEntity.ok(new ApiResponse<>(true, getMessage("please_verify_your_order"), response));

        }
        return ResponseEntity.ok(new ApiResponse<>(false, getMessage("error_try_later"), null));
    }


    @PutMapping(RouteConstants.ClientPackage.UPDATE)
    public ResponseEntity<ApiResponse<PackageDTO>> updatePackage(
            @Valid @RequestBody CreatePackageRequest request,
            @PathVariable Long packageId,
            @RequestHeader("Authorization") String authHeader) throws BadRequestException {

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            PackageDTO response = packageService.updatePackageByClient(packageId, request, token);
            return ResponseEntity.ok(new ApiResponse<>(true, "", response));

        }
        return ResponseEntity.ok(new ApiResponse<>(false, getMessage("error_try_later"), null));
    }


    @PostMapping(RouteConstants.ClientPackage.CHECK_PACKAGE_BILL)
    public ResponseEntity<ApiResponse<PackageBillDTO>> CheckPackageBill(
            @Valid @RequestBody CheckPackageBillRequest request,
            @RequestHeader("Authorization") String authHeader) throws BadRequestException {

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            PackageBillDTO response = packageService.CheckPackageBill(request, token);
            return ResponseEntity.ok(new ApiResponse<>(true, "", response));

        }

        return ResponseEntity.ok(new ApiResponse<>(false, getMessage("error_try_later"), null));
    }

    @PostMapping(RouteConstants.ClientPackage.SIMULATE)
    public ResponseEntity<ApiResponse<PackageBillDTO>> simulate(
            @Valid @RequestBody SimulateCreatePackage request,
            @RequestHeader("Authorization") String authHeader) throws BadRequestException {

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            PackageBillDTO response = packageService.simulate(request, token);
            return ResponseEntity.ok(new ApiResponse<>(true, "", response));

        }

        return ResponseEntity.ok(new ApiResponse<>(false, getMessage("error_try_later"), null));
    }

    @PostMapping(RouteConstants.ClientPackage.SENT_PACKAGES)
    public ResponseEntity<ApiResponse<PaginatedResponse<PackageSummaryRecord>>> sentPackages(
            @RequestBody(required = false) FilterPackagesList request,
            @RequestParam(defaultValue = "0") int page,
            @RequestHeader("Authorization") String authHeader) throws BadRequestException {

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            Pageable pageable = PageRequest.of(page, DEFAULT_PAGE_SIZE);


            Page<PackageSummaryRecord> responsePage = packageService.getMySendingPackages(request, token, pageable);

            PaginatedResponse<PackageSummaryRecord> paginatedResponse = new PaginatedResponse<>(
                    responsePage.getContent(),
                    responsePage.getNumber(),
                    responsePage.getSize(),
                    responsePage.getTotalElements(),
                    responsePage.getTotalPages()
            );

            return ResponseEntity.ok( new ApiResponse<>(true, "", paginatedResponse));


        }

        return ResponseEntity.ok(new ApiResponse<>(false, getMessage("error_try_later"), null));
    }


    @PostMapping(RouteConstants.ClientPackage.RECEIVED_PACKAGES)
    public ResponseEntity<ApiResponse<PaginatedResponse<PackageSummaryRecord>>> receivePackages(
            @RequestBody(required = false) FilterPackagesList request,
            @RequestParam(defaultValue = "0") int page,
            @RequestHeader("Authorization") String authHeader) throws BadRequestException {

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            Pageable pageable = PageRequest.of(page, DEFAULT_PAGE_SIZE);


            Page<PackageSummaryRecord> responsePage = packageService.getMyReceivedPackages(request, token, pageable);

            PaginatedResponse<PackageSummaryRecord> paginatedResponse = new PaginatedResponse<>(
                    responsePage.getContent(),
                    responsePage.getNumber(),
                    responsePage.getSize(),
                    responsePage.getTotalElements(),
                    responsePage.getTotalPages()
            );

            return ResponseEntity.ok( new ApiResponse<>(true, "", paginatedResponse));


        }

        return ResponseEntity.ok(new ApiResponse<>(false, getMessage("error_try_later"), null));
    }



    @PostMapping(RouteConstants.ClientPackage.ALL_PACKAGES)
    public ResponseEntity<ApiResponse<PaginatedResponse<PackageSummaryRecord>>> myPackages(
            @RequestBody(required = false) FilterPackagesList request,
            @RequestParam(defaultValue = "0") int page,
            @RequestHeader("Authorization") String authHeader) {

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            Pageable pageable = PageRequest.of(page, DEFAULT_PAGE_SIZE);


            Page<PackageSummaryRecord> responsePage = packageService.getMyPackages(request, token, pageable);

            PaginatedResponse<PackageSummaryRecord> paginatedResponse = new PaginatedResponse<>(
                    responsePage.getContent(),
                    responsePage.getNumber(),
                    responsePage.getSize(),
                    responsePage.getTotalElements(),
                    responsePage.getTotalPages()
            );

            return ResponseEntity.ok( new ApiResponse<>(true, "", paginatedResponse));


        }

        return ResponseEntity.ok(new ApiResponse<>(false, getMessage("error_try_later"), null));
    }

    @PostMapping(RouteConstants.ClientPackage.VERIFY)
    public ResponseEntity<ApiResponse<Void>> verifyOtp(@PathVariable Long packageId,
                                                               @Valid @RequestBody VerifyOtpRequest request,
                                                       @RequestHeader("Authorization") String authHeader)  throws BadRequestException {


        String token = authHeader.substring(7);

        packageService.verifyPackageOtp(request,token, packageId);

        String message = getMessage("order_placed_successfully");
        return ResponseEntity.ok(new ApiResponse<>(true, message, null));
    }

    @GetMapping(RouteConstants.ClientPackage.VIEW_PACKAGE)
    public ResponseEntity<ApiResponse<PackageDTO>> viewPackage(@PathVariable Long packageId,
                                                       @RequestHeader("Authorization") String authHeader)  throws BadRequestException {


        String token = authHeader.substring(7);

        PackageDTO packageDTO = packageService.viewPackage(token, packageId);

        String message = getMessage("order_placed_successfully");
        return ResponseEntity.ok(new ApiResponse<>(true, message, packageDTO));
    }


    @PostMapping(RouteConstants.ClientPackage.RESEND_CODE)
    public ResponseEntity<ApiResponse<Void>> resendVerificationCode(@PathVariable Long packageId,
                                            @Valid @RequestBody ResendOtpRequest request,
                                                                    @RequestHeader("Authorization") String authHeader
    ) throws BadRequestException {

        String token = authHeader.substring(7);

        packageService.resendPackageOtp(request, token, packageId);

        String message = getMessage("resend_verification_code");


        return ResponseEntity.status(HttpStatus.OK).body(
                new ApiResponse<>(true, message, null)
        );
    }

}
