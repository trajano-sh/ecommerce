package br.com.erp.ecommerce.modules.purchase.service;

import br.com.erp.ecommerce.core.exception.BusinessException;
import br.com.erp.ecommerce.core.exception.NotFoundException;
import br.com.erp.ecommerce.core.util.PageResponse;
import br.com.erp.ecommerce.modules.product.domain.Product;
import br.com.erp.ecommerce.modules.product.dto.request.StockEntryRequest;
import br.com.erp.ecommerce.modules.product.repository.ProductRepository;
import br.com.erp.ecommerce.modules.product.service.ProductService;
import br.com.erp.ecommerce.modules.purchase.domain.Purchase;
import br.com.erp.ecommerce.modules.purchase.domain.PurchaseItem;
import br.com.erp.ecommerce.modules.purchase.dto.request.PurchaseItemRequest;
import br.com.erp.ecommerce.modules.purchase.dto.request.PurchaseRequest;
import br.com.erp.ecommerce.modules.purchase.dto.request.PurchaseUpdateRequest;
import br.com.erp.ecommerce.modules.purchase.dto.response.PurchaseResponse;
import br.com.erp.ecommerce.modules.purchase.mapper.PurchaseMapper;
import br.com.erp.ecommerce.modules.purchase.repository.PurchaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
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
    private final ProductService productService;

    @Transactional
    public PurchaseResponse create(PurchaseRequest request) {
        validateTotal(request);

        request.itens().stream()
                .sorted(Comparator.comparing(PurchaseItemRequest::produtoId))
                .forEach(item -> productService.registerEntry(
                        item.produtoId(),
                        new StockEntryRequest(item.quantidade(), item.custoUnitario(), "Compra NF " + request.numeroNota())));

        Map<Long, Product> productsById = loadProducts(request.itens());
        Purchase purchase = mapper.toEntity(request, productsById);
        return mapper.fromEntity(repository.save(purchase));
    }

    @Transactional
    public PurchaseResponse update(Long purchaseId, PurchaseUpdateRequest request) {
        Purchase purchase = findPurchaseById(purchaseId);
        mapper.updateEntity(purchase, request);

        if (request.valorFrete() != null) {
            purchase.setValorTotal(sumSubtotals(purchase).add(purchase.getValorFrete()));
        }
        return mapper.fromEntity(purchase);
    }

    @Transactional
    public void delete(Long purchaseId) {
        Purchase purchase = findPurchaseById(purchaseId);

        purchase.getItems().stream()
                .sorted(Comparator.comparing((PurchaseItem item) -> item.getProduct().getId()))
                .forEach(item -> productService.revertEntry(
                        item.getProduct().getId(), item.getQuantidade(), item.getCustoUnitario()));

        repository.delete(purchase);
    }

    public PageResponse<PurchaseResponse> listAll(Pageable pageable) {
        return PageResponse.from(repository.findAll(pageable).map(mapper::fromEntity));
    }

    public PurchaseResponse findById(Long purchaseId) {
        return mapper.fromEntity(findPurchaseById(purchaseId));
    }

    private void validateTotal(PurchaseRequest request) {
        BigDecimal soma = request.itens().stream()
                .map(item -> item.custoUnitario().multiply(BigDecimal.valueOf(item.quantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (soma.add(request.valorFrete()).compareTo(request.valorTotal()) != 0)
            throw new BusinessException("O valor total não confere com a soma dos itens mais o frete.", HttpStatus.BAD_REQUEST);
    }

    private BigDecimal sumSubtotals(Purchase purchase) {
        return purchase.getItems().stream()
                .map(PurchaseItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Map<Long, Product> loadProducts(List<PurchaseItemRequest> itens) {
        List<Long> ids = itens.stream().map(PurchaseItemRequest::produtoId).distinct().toList();

        Map<Long, Product> productsById = productRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        if (productsById.size() != ids.size())
            throw new NotFoundException("Um ou mais produtos não foram encontrados.");
        return productsById;
    }

    private Purchase findPurchaseById(Long purchaseId) {
        return repository.findById(purchaseId)
                .orElseThrow(() -> new NotFoundException("Compra não foi encontrada."));
    }
}