package com.system_sales.service;

import com.system_sales.model.Product;
import com.system_sales.model.StockLog;
import com.system_sales.repository.ProductRepository;
import com.system_sales.repository.StockLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StockLogService {

    private final StockLogRepository stockLogRepository;
    private final ProductRepository productRepository;

    @Transactional
    public StockLog log(Long productId, int quantityChange, String logType) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));
        StockLog log = StockLog.builder()
                .product(product)
                .quantityChange(quantityChange)
                .logType(logType != null ? logType : "MANUAL")
                .build();
        return stockLogRepository.save(log);
    }
}
