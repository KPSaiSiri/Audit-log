package com.audit.auditframework.controller;

import com.audit.auditframework.audit.AuditService;
import com.audit.auditframework.dto.ApiResponse;
import com.audit.auditframework.util.ResponseUtil;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllAudits() {

        return ResponseEntity.ok(
                ResponseUtil.success(
                        auditService.getAllAudits(),
                        "Audit Logs Fetched Successfully"));
    }

    @GetMapping("/correlation/{correlationId}")
    public ResponseEntity<ApiResponse<?>> getAuditByCorrelationId(
            @PathVariable String correlationId) {

        return ResponseEntity.ok(
                ResponseUtil.success(
                        auditService.getAuditByCorrelationId(correlationId),
                        "Audit fetched successfully"));
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<ApiResponse<?>> getAuditByUsername(
            @PathVariable String username) {

        return ResponseEntity.ok(
                ResponseUtil.success(
                        auditService.getAuditByUsername(username),
                        "User Audit Logs"));
    }

    @GetMapping("/failed-transactions")
    public ResponseEntity<ApiResponse<?>> getFailedTransactions() {

        return ResponseEntity.ok(
                ResponseUtil.success(
                        auditService.getFailedTransactions(),
                        "Failed Transactions"));
    }

}