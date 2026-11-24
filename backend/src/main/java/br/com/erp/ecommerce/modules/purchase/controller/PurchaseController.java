package br.com.erp.ecommerce.modules.purchase.controller;

import br.com.erp.ecommerce.core.util.PageResponse;
import br.com.erp.ecommerce.modules.purchase.dto.request.PurchaseRequest;
import br.com.erp.ecommerce.modules.purchase.dto.request.PurchaseUpdateRequest;
import br.com.erp.ecommerce.modules.purchase.dto.response.PurchaseResponse;
import br.com.erp.ecommerce.modules.purchase.service.PurchaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/purchases")
public class PurchaseController {
    private final PurchaseService service;

    @PostMapping
    public ResponseEntity<PurchaseResponse> create(@RequestBody @Valid PurchaseRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @GetMapping
    public ResponseEntity<PageResponse<PurchaseResponse>> listAll(@PageableDefault Pageable pageable) {
        return ResponseEntity.ok(service.listAll(pageable));
    }

    @DeleteMapping("/{purchaseId}")
    public ResponseEntity<Void> delete(@PathVariable Long purchaseId) {
        service.delete(purchaseId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{purchaseId}")
    public ResponseEntity<PurchaseResponse> findById(@PathVariable Long purchaseId) {
        return ResponseEntity.ok(service.findById(purchaseId));
    }

    @PutMapping("/{purchaseId}")
    public ResponseEntity<PurchaseResponse> update(@PathVariable Long purchaseId, @RequestBody @Valid PurchaseUpdateRequest request) {
        return ResponseEntity.ok(service.update(purchaseId, request));
    }
}
