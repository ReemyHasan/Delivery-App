package com.qlc.modules.packet.controller;

import com.qlc.general.constants.RouteConstants;
import com.qlc.general.response.ApiResponse;
import com.qlc.modules.packet.dto.request.CreatePackageRequest;
import com.qlc.modules.packet.dto.response.PackageBillDTO;
import com.qlc.modules.packet.dto.response.PackageDTO;
import com.qlc.modules.packet.service.PackageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

}
