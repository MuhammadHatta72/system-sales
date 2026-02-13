package com.system_sales.controller;

import com.system_sales.dto.ApiResponse;
import com.system_sales.dto.CategoryRequest;
import com.system_sales.dto.CategoryResponse;
import com.system_sales.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping(path = "/", consumes = "application/json", produces = "application/json")
    public ResponseEntity<ApiResponse<CategoryResponse>> create(@Valid @RequestBody CategoryRequest request) {
        CategoryResponse data = categoryService.create(request);
        return ResponseEntity.ok(
                ApiResponse.<CategoryResponse>builder()
                        .message("Category created successfully")
                        .data(data)
                        .errors(null)
                        .build()
        );
    }

    @GetMapping(path = "/list", produces = "application/json")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAll() {
        List<CategoryResponse> data = categoryService.findAll();
        return ResponseEntity.ok(
                ApiResponse.<List<CategoryResponse>>builder()
                        .message("Categories fetched successfully")
                        .data(data)
                        .errors(null)
                        .build()
        );
    }

    @GetMapping(path = "/{id}", produces = "application/json")
    public ResponseEntity<ApiResponse<CategoryResponse>> getById(@PathVariable Long id) {
        CategoryResponse data = categoryService.findById(id);
        return ResponseEntity.ok(
                ApiResponse.<CategoryResponse>builder()
                        .message("Category fetched successfully")
                        .data(data)
                        .errors(null)
                        .build()
        );
    }

    @PutMapping(path = "/update/{id}", consumes = "application/json", produces = "application/json")
    public ResponseEntity<ApiResponse<CategoryResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {
        CategoryResponse data = categoryService.update(id, request);
        return ResponseEntity.ok(
                ApiResponse.<CategoryResponse>builder()
                        .message("Category updated successfully")
                        .data(data)
                        .errors(null)
                        .build()
        );
    }

    @DeleteMapping(path = "/delete/{id}", produces = "application/json")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        categoryService.deleteById(id);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .message("Category deleted successfully")
                        .data(null)
                        .errors(null)
                        .build()
        );
    }
}
