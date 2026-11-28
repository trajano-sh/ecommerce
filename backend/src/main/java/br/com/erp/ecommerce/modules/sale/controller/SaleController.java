package br.com.erp.ecommerce.modules.sale.controller;

import br.com.erp.ecommerce.core.util.PageResponse;
import br.com.erp.ecommerce.modules.sale.dto.request.SaleItemRequest;
import br.com.erp.ecommerce.modules.sale.dto.request.SaleRequest;
import br.com.erp.ecommerce.modules.sale.dto.request.SaleUpdateRequest;
import br.com.erp.ecommerce.modules.sale.dto.response.SaleResponse;
import br.com.erp.ecommerce.modules.sale.service.SaleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/vendas")
public class SaleController {
    private final SaleService service;

    @PostMapping
    public ResponseEntity<SaleResponse> create(@RequestBody @Valid SaleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PostMapping("/{saleId}/itens/produtos/{productId}")
    public ResponseEntity<SaleResponse> createItem(@PathVariable Long saleId, @PathVariable Long productId, @RequestBody @Valid SaleItemRequest request) {
        return ResponseEntity.ok(service.addSaleItem(saleId, productId, request));
    }

    @GetMapping("/{saleId}")
    public ResponseEntity<SaleResponse> findById(@PathVariable Long saleId) {
        return ResponseEntity.ok(service.findById(saleId));
    }

    @GetMapping
    public ResponseEntity<PageResponse<SaleResponse>> listAll(@PageableDefault Pageable pageable) {
        return ResponseEntity.ok(service.listAll(pageable));
    }

    @PutMapping("/{saleId}")
    public ResponseEntity<SaleResponse> update(@PathVariable Long saleId, @RequestBody SaleUpdateRequest request) {
        return ResponseEntity.ok(service.update(saleId, request));
    }

    @DeleteMapping("/{saleId}")
    public ResponseEntity<Void> delete(@PathVariable Long saleId) {
        service.delete(saleId);
        return ResponseEntity.noContent().build();
    }
}
