package com.employee.modules.shared.controller;

import com.employee.general.constants.RouteConstants;
import com.employee.infrastructure.service.MobileLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class MobileLogController {

    @Autowired
    private MobileLogService mobileLogService;

    public static record MobileLogRequest(String logs) {}

    @PostMapping(RouteConstants.MobileLog.ROOT)
    public ResponseEntity<String> saveMobileLogs(
            @RequestHeader(name = "X-Device-Id", required = true) String deviceId,
            @RequestBody MobileLogRequest request) {


        if (request == null || request.logs() == null || request.logs().isBlank()) {
            return ResponseEntity.badRequest().body("Empty logs");
        }

        mobileLogService.saveMobileLog(deviceId, request.logs());

        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Log queued");
    }


}
