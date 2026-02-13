package com.system_sales.service;

import com.system_sales.dto.SupplierRequest;
import com.system_sales.dto.SupplierResponse;
import com.system_sales.model.Supplier;
import com.system_sales.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;

    @Transactional
    public SupplierResponse create(SupplierRequest request) {
        Supplier entity = Supplier.builder()
                .supplierName(request.getSupplierName())
                .contact(request.getContact())
                .address(request.getAddress())
                .build();
        entity = supplierRepository.save(entity);
        return toResponse(entity);
    }

    public List<SupplierResponse> findAll() {
        return supplierRepository.findAll().stream().map(this::toResponse).toList();
    }

    public SupplierResponse findById(Long id) {
        Supplier entity = supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supplier not found with id: " + id));
        return toResponse(entity);
    }

    @Transactional
    public SupplierResponse update(Long id, SupplierRequest request) {
        Supplier entity = supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supplier not found with id: " + id));
        entity.setSupplierName(request.getSupplierName());
        entity.setContact(request.getContact());
        entity.setAddress(request.getAddress());
        entity = supplierRepository.save(entity);
        return toResponse(entity);
    }

    @Transactional
    public void deleteById(Long id) {
        if (!supplierRepository.existsById(id)) {
            throw new RuntimeException("Supplier not found with id: " + id);
        }
        supplierRepository.deleteById(id);
    }

    private SupplierResponse toResponse(Supplier entity) {
        return SupplierResponse.builder()
                .id(entity.getId())
                .supplierName(entity.getSupplierName())
                .contact(entity.getContact())
                .address(entity.getAddress())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
