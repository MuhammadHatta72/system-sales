package com.system_sales.controller;

import com.system_sales.dto.ApiResponse;
import com.system_sales.dto.SupplierRequest;
import com.system_sales.dto.SupplierResponse;
import com.system_sales.service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    @PostMapping(path = "/", consumes = "application/json", produces = "application/json")
    public ResponseEntity<ApiResponse<SupplierResponse>> create(@Valid @RequestBody SupplierRequest request) {
        SupplierResponse data = supplierService.create(request);
        return ResponseEntity.ok(
                ApiResponse.<SupplierResponse>builder()
                        .message("Supplier created successfully")
                        .data(data)
                        .errors(null)
                        .build()
        );
    }

    @GetMapping(path = "/list", produces = "application/json")
    public ResponseEntity<ApiResponse<List<SupplierResponse>>> getAll() {
        List<SupplierResponse> data = supplierService.findAll();
        return ResponseEntity.ok(
                ApiResponse.<List<SupplierResponse>>builder()
                        .message("Suppliers fetched successfully")
                        .data(data)
                        .errors(null)
                        .build()
        );
    }

    @GetMapping(path = "/{id}", produces = "application/json")
    public ResponseEntity<ApiResponse<SupplierResponse>> getById(@PathVariable Long id) {
        SupplierResponse data = supplierService.findById(id);
        return ResponseEntity.ok(
                ApiResponse.<SupplierResponse>builder()
                        .message("Supplier fetched successfully")
                        .data(data)
                        .errors(null)
                        .build()
        );
    }

    @PutMapping(path = "/update/{id}", consumes = "application/json", produces = "application/json")
    public ResponseEntity<ApiResponse<SupplierResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody SupplierRequest request) {
        SupplierResponse data = supplierService.update(id, request);
        return ResponseEntity.ok(
                ApiResponse.<SupplierResponse>builder()
                        .message("Supplier updated successfully")
                        .data(data)
                        .errors(null)
                        .build()
        );
    }

    @DeleteMapping(path = "/delete/{id}", produces = "application/json")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        supplierService.deleteById(id);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .message("Supplier deleted successfully")
                        .data(null)
                        .errors(null)
                        .build()
        );
    }
}
