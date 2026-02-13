package com.system_sales.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.system_sales.dto.SalesTransactionPayload;
import com.system_sales.dto.TransactionDetailItem;
import com.system_sales.dto.TransactionDetailResponse;
import com.system_sales.dto.TransactionRequest;
import com.system_sales.dto.TransactionResponse;
import com.system_sales.model.Product;
import com.system_sales.model.TransactionDetail;
import com.system_sales.model.TransactionHistory;
import com.system_sales.repository.ProductRepository;
import com.system_sales.repository.TransactionHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionHistoryRepository transactionHistoryRepository;
    private final ProductRepository productRepository;
    private final StockLogService stockLogService;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${kafka.topic.name:sales-transaction-hatta}")
    private String transactionTopic;

    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        BigDecimal totalPrice = BigDecimal.ZERO;
        List<TransactionDetail> details = new ArrayList<>();

        for (TransactionDetailItem item : request.getDetails()) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found with id: " + item.getProductId()));
            if (product.getCurrentStock() == null || product.getCurrentStock() < item.getQty()) {
                throw new RuntimeException("Insufficient stock for product id: " + product.getId());
            }
            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQty()));
            totalPrice = totalPrice.add(lineTotal);

            TransactionDetail detail = TransactionDetail.builder()
                    .product(product)
                    .qty(item.getQty())
                    .price(product.getPrice())
                    .totalPrice(lineTotal)
                    .build();
            details.add(detail);
        }

        TransactionHistory transaction = TransactionHistory.builder()
                .transactionDate(LocalDate.now())
                .totalPrice(totalPrice)
                .build();

        for (TransactionDetail d : details) {
            d.setTransaction(transaction);
            transaction.getDetails().add(d);
            Product p = d.getProduct();
            int newStock = (p.getCurrentStock() != null ? p.getCurrentStock() : 0) - d.getQty();
            p.setCurrentStock(newStock);
            productRepository.save(p);
            stockLogService.log(p.getId(), -d.getQty(), "SALE");
        }

        transaction = transactionHistoryRepository.save(transaction);

        TransactionResponse response = toResponse(transaction);
        sendToKafka(transaction);
        return response;
    }

    /** Producer: kirim SalesTransactionPayload ke topic sales-transaction-hatta untuk consumer di system-sales-api. */
    private void sendToKafka(TransactionHistory transaction) {
        try {
            SalesTransactionPayload payload = toSalesTransactionPayload(transaction);
            String json = objectMapper.writeValueAsString(payload);
            int itemCount = payload.getDetails() != null ? payload.getDetails().size() : 0;
            log.info("[KAFKA PRODUCER] Mengirim transaksi ke topic {} | transactionId={} | date={} | totalPrice={} | items={}",
                    transactionTopic, transaction.getId(), payload.getTransactionDate(), payload.getTotalPrice(), itemCount);
            kafkaTemplate.send(transactionTopic, String.valueOf(transaction.getId()), json);
            log.info("[KAFKA PRODUCER] Berhasil mengirim transaksi id={} ke topic {}", transaction.getId(), transactionTopic);
        } catch (JsonProcessingException e) {
            log.error("[KAFKA PRODUCER] Gagal mengirim transaksi ke Kafka: {}", e.getMessage(), e);
        }
    }

    private SalesTransactionPayload toSalesTransactionPayload(TransactionHistory t) {
        List<SalesTransactionPayload.SalesTransactionDetailPayload> details = t.getDetails().stream()
                .map(d -> SalesTransactionPayload.SalesTransactionDetailPayload.builder()
                        .productId(d.getProduct().getId())
                        .productName(d.getProduct().getProductName())
                        .qty(d.getQty())
                        .price(d.getPrice())
                        .totalPrice(d.getTotalPrice())
                        .build())
                .collect(Collectors.toList());
        return SalesTransactionPayload.builder()
                .transactionDate(t.getTransactionDate())
                .totalPrice(t.getTotalPrice())
                .details(details)
                .build();
    }

    private TransactionResponse toResponse(TransactionHistory entity) {
        List<TransactionDetailResponse> detailResponses = entity.getDetails().stream()
                .map(d -> TransactionDetailResponse.builder()
                        .productId(d.getProduct().getId())
                        .productName(d.getProduct().getProductName())
                        .qty(d.getQty())
                        .price(d.getPrice())
                        .totalPrice(d.getTotalPrice())
                        .build())
                .toList();
        return TransactionResponse.builder()
                .id(entity.getId())
                .transactionDate(entity.getTransactionDate())
                .totalPrice(entity.getTotalPrice())
                .createdAt(entity.getCreatedAt())
                .details(detailResponses)
                .build();
    }
}
