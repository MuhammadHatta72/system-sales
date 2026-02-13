package com.system_sales.controller;

import com.system_sales.dto.ApiResponse;
import com.system_sales.dto.ProductRequest;
import com.system_sales.dto.ProductResponse;
import com.system_sales.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping(path = "/", consumes = "application/json", produces = "application/json")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(@Valid @RequestBody ProductRequest request) {
        ProductResponse data = productService.create(request);
        return ResponseEntity.ok(
                ApiResponse.<ProductResponse>builder()
                        .message("Product created successfully")
                        .data(data)
                        .errors(null)
                        .build()
        );
    }

    @GetMapping(path = "/list", produces = "application/json")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProducts() {
        List<ProductResponse> data = productService.findAll();
        return ResponseEntity.ok(
                ApiResponse.<List<ProductResponse>>builder()
                        .message("Products fetched successfully")
                        .data(data)
                        .errors(null)
                        .build()
        );
    }

    @GetMapping(path = "/{id}", produces = "application/json")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
        ProductResponse data = productService.findById(id);
        return ResponseEntity.ok(
                ApiResponse.<ProductResponse>builder()
                        .message("Product fetched successfully")
                        .data(data)
                        .errors(null)
                        .build()
        );
    }

    @PutMapping(path = "/update/{id}", consumes = "application/json", produces = "application/json")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        ProductResponse data = productService.update(id, request);
        return ResponseEntity.ok(
                ApiResponse.<ProductResponse>builder()
                        .message("Product updated successfully")
                        .data(data)
                        .errors(null)
                        .build()
        );
    }

    @DeleteMapping(path = "/delete/{id}", produces = "application/json")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.deleteById(id);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .message("Product deleted successfully")
                        .data(null)
                        .errors(null)
                        .build()
        );
    }
}
