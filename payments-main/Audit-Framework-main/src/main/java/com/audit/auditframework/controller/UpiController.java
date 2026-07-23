package com.audit.auditframework.controller;


import com.audit.auditframework.annotation.Auditable;
import com.audit.auditframework.dto.ApiResponse;
import com.audit.auditframework.dto.UpiTransactionRequest;
import com.audit.auditframework.service.UpiService;
import com.audit.auditframework.util.ResponseUtil;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/upi")
@RequiredArgsConstructor
public class UpiController {


    private final UpiService upiService;



    @PostMapping("/validate-vpa")
    @Auditable(
            module = "UPI",
            action = "VALIDATE_VPA"
    )
    public ResponseEntity<ApiResponse<String>> validateVPA(
            @RequestParam String vpa) {


        return ResponseEntity.ok(
                ResponseUtil.success(
                        upiService.validateVPA(vpa),
                        "VPA Validated Successfully"
                )
        );
    }




    @PostMapping("/send-money")
    @Auditable(
            module = "UPI",
            action = "SEND_MONEY"
    )
    public ResponseEntity<ApiResponse<String>> sendMoney(
            @Valid @RequestBody UpiTransactionRequest request) {


        return ResponseEntity.ok(
                ResponseUtil.success(
                        upiService.sendMoney(request),
                        "Money Sent Successfully"
                )
        );
    }





    @PostMapping("/request-money")
    @Auditable(
            module = "UPI",
            action = "REQUEST_MONEY"
    )
    public ResponseEntity<ApiResponse<String>> requestMoney(
            @Valid @RequestBody UpiTransactionRequest request) {


        return ResponseEntity.ok(
                ResponseUtil.success(
                        upiService.requestMoney(request),
                        "Money Request Sent Successfully"
                )
        );
    }





    @GetMapping("/history/{vpa}")
    @Auditable(
            module = "UPI",
            action = "TRANSACTION_HISTORY"
    )
    public ResponseEntity<ApiResponse<?>> transactionHistory(
            @PathVariable String vpa) {


        return ResponseEntity.ok(
                ResponseUtil.success(
                        upiService.transactionHistory(vpa),
                        "Transaction History"
                )
        );
    }

}