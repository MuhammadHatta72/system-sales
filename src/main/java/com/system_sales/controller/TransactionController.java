package com.system_sales.controller;

import com.system_sales.dto.ApiResponse;
import com.system_sales.dto.TransactionRequest;
import com.system_sales.dto.TransactionResponse;
import com.system_sales.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping(path = "/", consumes = "application/json", produces = "application/json")
    public ResponseEntity<ApiResponse<TransactionResponse>> create(@Valid @RequestBody TransactionRequest request) {
        TransactionResponse data = transactionService.create(request);
        return ResponseEntity.ok(
                ApiResponse.<TransactionResponse>builder()
                        .message("Transaction created successfully and sent to Kafka")
                        .data(data)
                        .errors(null)
                        .build()
        );
    }
}
