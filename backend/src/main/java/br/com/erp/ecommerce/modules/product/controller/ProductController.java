package br.com.erp.ecommerce.modules.product.controller;

import br.com.erp.ecommerce.core.util.PageResponse;
import br.com.erp.ecommerce.modules.product.dto.request.ProductRequest;
import br.com.erp.ecommerce.modules.product.dto.request.ProductUpdateRequest;
import br.com.erp.ecommerce.modules.product.dto.request.StockEntryRequest;
import br.com.erp.ecommerce.modules.product.dto.response.ProductResponse;
import br.com.erp.ecommerce.modules.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/produtos")
public class ProductController {
    private final ProductService service;

    @PostMapping
    public ResponseEntity<ProductResponse> create(@RequestBody @Valid ProductRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @GetMapping
    public ResponseEntity<PageResponse<ProductResponse>> listAll(@PageableDefault Pageable pageable) {
        return ResponseEntity.ok(service.listAll(pageable));
    }

    @PostMapping("/{productId}/entrada-estoque")
    public ResponseEntity<ProductResponse> registerStock(@RequestBody @Valid StockEntryRequest request, @PathVariable Long productId) {
        return ResponseEntity.ok(service.registerEntry(productId, request));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<ProductResponse> update(@PathVariable Long productId, @RequestBody @Valid ProductUpdateRequest request) {
        return ResponseEntity.ok(service.update(productId, request));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponse> findById(@PathVariable Long productId) {
        return ResponseEntity.ok(service.findById(productId));
    }

    @GetMapping("/sku/{sku}")
    public ResponseEntity<ProductResponse> findBySku(@PathVariable(name = "sku") String sku) {
        return ResponseEntity.ok(service.findBySku(sku));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> delete(@PathVariable Long productId) {
        service.delete(productId);
        return ResponseEntity.noContent().build();
    }
}
