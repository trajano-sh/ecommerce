package br.com.erp.ecommerce.modules.purchase.service;

import br.com.erp.ecommerce.core.exception.NotFoundException;
import br.com.erp.ecommerce.core.util.PageResponse;
import br.com.erp.ecommerce.modules.product.domain.Product;
import br.com.erp.ecommerce.modules.product.repository.ProductRepository;
import br.com.erp.ecommerce.modules.purchase.domain.Purchase;
import br.com.erp.ecommerce.modules.purchase.dto.request.PurchaseItemRequest;
import br.com.erp.ecommerce.modules.purchase.dto.request.PurchaseRequest;
import br.com.erp.ecommerce.modules.purchase.dto.request.PurchaseUpdateRequest;
import br.com.erp.ecommerce.modules.purchase.dto.response.PurchaseResponse;
import br.com.erp.ecommerce.modules.purchase.mapper.PurchaseMapper;
import br.com.erp.ecommerce.modules.purchase.repository.PurchaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseService {
    private final PurchaseRepository repository;
    private final PurchaseMapper mapper;
    private final ProductRepository productRepository;

    @Transactional
    public PurchaseResponse create(PurchaseRequest request) {
        Map<Long, Product> productsById = loadProducts(request.itens());
        Purchase purchase = mapper.toEntity(request, productsById);
        return mapper.fromEntity(repository.save(purchase));
    }

    @Transactional
    public PurchaseResponse update(Long purchaseId, PurchaseUpdateRequest request) {
        Map<Long, Product> productsById = loadProducts(request.itens());
        Purchase purchase = findPurchaseById(purchaseId);
        mapper.updateEntity(purchase, request, productsById);
        return mapper.fromEntity(purchase);
    }

    @Transactional
    public void delete(Long purchaseId) {
        repository.delete(findPurchaseById(purchaseId));
    }

    public PageResponse<PurchaseResponse> listAll(Pageable pageable) {
        return PageResponse.from(repository.findAll(pageable).map(mapper::fromEntity));
    }

    public PurchaseResponse findById(Long purchaseId) {
        return mapper.fromEntity(findPurchaseById(purchaseId));
    }

    private Purchase findPurchaseById(Long purchaseId) {
        return repository.findById(purchaseId).orElseThrow(() -> new NotFoundException("Compra não foi encotrada."));
    }

    private Map<Long, Product> loadProducts(List<PurchaseItemRequest> itens) {
        List<Long> ids = itens.stream().map(PurchaseItemRequest::produtoId).distinct().toList();

        Map<Long, Product> productsById = productRepository.findAllById(ids).stream().collect(Collectors.toMap(Product::getId, Function.identity()));

        if (productsById.size() != ids.size())
            throw new NotFoundException("Um ou mais produtos nao foram encontrados.");
        return productsById;
    }
}
