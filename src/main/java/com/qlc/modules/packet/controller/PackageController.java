package com.qlc.modules.packet.controller;

import com.qlc.general.constants.RouteConstants;
import com.qlc.general.response.ApiResponse;
import com.qlc.general.utils.PaginatedResponse;
import com.qlc.modules.packet.dto.request.CreatePackageRequest;
import com.qlc.modules.packet.dto.request.FilterPackagesList;
import com.qlc.modules.packet.dto.request.GuestCreatePackageRequest;
import com.qlc.modules.packet.dto.request.SimulatePackageRequest;
import com.qlc.modules.packet.dto.response.PackageBillDTO;
import com.qlc.modules.packet.dto.response.PackageDTO;
import com.qlc.modules.packet.dto.response.PackageSummaryRecord;
import com.qlc.modules.packet.service.PackageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.qlc.general.constants.Constants.DEFAULT_PAGE_SIZE;
import static com.qlc.general.utils.PublicFunctions.getMessage;

@RestController
@RequiredArgsConstructor
@Validated
public class PackageController {

    private final PackageService packageService;

    @PostMapping(RouteConstants.ClientPackage.CREATE)
    public ResponseEntity<ApiResponse<PackageDTO>> createPackage(
            @Valid @RequestBody CreatePackageRequest request,
            @RequestHeader("Authorization") String authHeader) throws BadRequestException {

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            PackageDTO response = packageService.createPackage(request, token);
            return ResponseEntity.ok(new ApiResponse<>(true, "", response));

        }
        return ResponseEntity.ok(new ApiResponse<>(false, getMessage("error_try_later"), null));
    }


    @PostMapping(RouteConstants.ClientPackage.SIMULATE)
    public ResponseEntity<ApiResponse<PackageBillDTO>> simulatePackage(
            @Valid @RequestBody SimulatePackageRequest request,
            @RequestHeader("Authorization") String authHeader) throws BadRequestException {

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            PackageBillDTO response = packageService.simulatePackageCreation(request, token);
            return ResponseEntity.ok(new ApiResponse<>(true, "", response));

        }

        return ResponseEntity.ok(new ApiResponse<>(false, getMessage("error_try_later"), null));
    }


//    @PostMapping(RouteConstants.GuestEndPoints.CREATE_PACKAGE)
//    public ResponseEntity<ApiResponse<PackageDTO>> createPackageAsGuest(
//            @Valid @RequestBody GuestCreatePackageRequest request) throws BadRequestException {
//        PackageDTO dto = packageService.createGuestPackage(request);
//        return ResponseEntity.ok(new ApiResponse<>(true, "", dto));
//    }


    @GetMapping(RouteConstants.ClientPackage.SENT_PACKAGES)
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


    @GetMapping(RouteConstants.ClientPackage.RECEIVED_PACKAGES)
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


}
