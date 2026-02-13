package com.system_sales.service;

import com.system_sales.dto.ProductRequest;
import com.system_sales.dto.ProductResponse;
import com.system_sales.model.Category;
import com.system_sales.model.Product;
import com.system_sales.model.Supplier;
import com.system_sales.repository.CategoryRepository;
import com.system_sales.repository.ProductRepository;
import com.system_sales.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private static final String LOG_TYPE_PURCHASE = "PURCHASE";
    private static final String LOG_TYPE_ADJUSTMENT = "ADJUSTMENT";

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final StockLogService stockLogService;

    @Transactional
    public ProductResponse create(ProductRequest request) {
        if (request.getProductName() == null || request.getProductName().isBlank()) {
            throw new RuntimeException("Product name is required");
        }
        if (request.getPrice() == null || request.getPrice().compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Price is required and must be >= 0");
        }
        if (request.getSku() != null && !request.getSku().isBlank() && productRepository.existsBySku(request.getSku().trim())) {
            throw new IllegalArgumentException("SKU already exists: " + request.getSku());
        }
        Category category = request.getCategoryId() != null
                ? categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + request.getCategoryId()))
                : null;
        Supplier supplier = request.getSupplierId() != null
                ? supplierRepository.findById(request.getSupplierId())
                .orElseThrow(() -> new RuntimeException("Supplier not found with id: " + request.getSupplierId()))
                : null;

        String sku = request.getSku() != null && !request.getSku().isBlank() ? request.getSku().trim() : null;
        Product entity = Product.builder()
                .sku(sku)
                .productName(request.getProductName())
                .category(category)
                .supplier(supplier)
                .currentStock(request.getCurrentStock() != null ? request.getCurrentStock() : 0)
                .price(request.getPrice())
                .build();
        entity = productRepository.save(entity);
        // Tambah produk baru = PURCHASE: log stok awal (boleh 0)
        int initialStock = entity.getCurrentStock() != null ? entity.getCurrentStock() : 0;
        stockLogService.log(entity.getId(), initialStock, LOG_TYPE_PURCHASE);
        return toResponse(entity);
    }

    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream().map(this::toResponse).toList();
    }

    public ProductResponse findById(Long id) {
        Product entity = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        return toResponse(entity);
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product entity = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        int oldStock = entity.getCurrentStock() != null ? entity.getCurrentStock() : 0;

        // Partial update: hanya ubah field yang dikirim (tidak null)
        if (request.getSku() != null) {
            String newSku = request.getSku().isBlank() ? null : request.getSku().trim();
            if (newSku != null && productRepository.existsBySkuAndIdNot(newSku, id)) {
                throw new IllegalArgumentException("SKU already exists: " + newSku);
            }
            entity.setSku(newSku);
        }
        if (request.getProductName() != null) {
            entity.setProductName(request.getProductName());
        }
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found with id: " + request.getCategoryId()));
            entity.setCategory(category);
        }
        if (request.getSupplierId() != null) {
            Supplier supplier = supplierRepository.findById(request.getSupplierId())
                    .orElseThrow(() -> new RuntimeException("Supplier not found with id: " + request.getSupplierId()));
            entity.setSupplier(supplier);
        }
        if (request.getCurrentStock() != null) {
            // Update stok = tambah stok lama dengan nilai yang dikirim (penyesuaian)
            int tambah = request.getCurrentStock();
            entity.setCurrentStock(oldStock + tambah);
        }
        if (request.getPrice() != null) {
            entity.setPrice(request.getPrice());
        }

        entity = productRepository.save(entity);

        // ADJUSTMENT di stock_log ketika user mengirim currentStock (nilai = jumlah yang ditambah)
        if (request.getCurrentStock() != null && request.getCurrentStock() != 0) {
            stockLogService.log(entity.getId(), request.getCurrentStock(), LOG_TYPE_ADJUSTMENT);
        }

        return toResponse(entity);
    }

    @Transactional
    public void deleteById(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    private ProductResponse toResponse(Product entity) {
        return ProductResponse.builder()
                .id(entity.getId())
                .sku(entity.getSku())
                .productName(entity.getProductName())
                .categoryId(entity.getCategory() != null ? entity.getCategory().getId() : null)
                .categoryName(entity.getCategory() != null ? entity.getCategory().getCategoryName() : null)
                .supplierId(entity.getSupplier() != null ? entity.getSupplier().getId() : null)
                .supplierName(entity.getSupplier() != null ? entity.getSupplier().getSupplierName() : null)
                .currentStock(entity.getCurrentStock())
                .price(entity.getPrice())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
