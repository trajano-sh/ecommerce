package br.com.erp.ecommerce.modules.product.service;

import br.com.erp.ecommerce.core.exception.BusinessException;
import br.com.erp.ecommerce.core.exception.NotFoundException;
import br.com.erp.ecommerce.core.util.PageResponse;
import br.com.erp.ecommerce.modules.product.domain.Product;
import br.com.erp.ecommerce.modules.product.dto.request.ProductRequest;
import br.com.erp.ecommerce.modules.product.dto.request.ProductUpdateRequest;
import br.com.erp.ecommerce.modules.product.dto.request.StockEntryRequest;
import br.com.erp.ecommerce.modules.product.dto.response.ProductResponse;
import br.com.erp.ecommerce.modules.product.mapper.ProductMapper;
import br.com.erp.ecommerce.modules.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {
    private final ProductRepository repository;
    private final ProductMapper mapper;

    @Transactional
    public ProductResponse create(ProductRequest request) {
        if (repository.existsBySku(request.sku()))
            throw new BusinessException("Codigo sku ja existe no banco de dados.", HttpStatus.CONFLICT);

        Product product = mapper.toEntity(request);

        int estoqueInicial = product.getQuantidadeEstoque() != null ? product.getQuantidadeEstoque() : 0;
        BigDecimal custoInicial = request.custoUnitario() != null ? request.custoUnitario() : BigDecimal.ZERO;

        product.setQuantidadeEstoque(estoqueInicial);
        product.setCustoMedio(estoqueInicial > 0 ? custoInicial : BigDecimal.ZERO);

        Product saved = repository.save(product);
        return mapper.fromEntity(saved);
    }

    @Transactional
    public ProductResponse findBySku(String sku) {
        return mapper.fromEntity(repository.findBySku(sku));
    }

    @Transactional
    public ProductResponse update(Long productId, ProductUpdateRequest request) {
        Product product = findByProductIdLock(productId);

        if (request.sku() != null && !request.sku().equals(product.getSku()) && repository.existsBySku(request.sku())) {
            throw new BusinessException("Código SKU já existe no banco de dados.", HttpStatus.CONFLICT);
        }

        mapper.updateEntity(product, request);
        return mapper.fromEntity(repository.save(product));
    }

    @Transactional
    public ProductResponse registerEntry(Long productId, StockEntryRequest request) {
        if (request.quantidade() <= 0)
            throw new BusinessException("Quantidade deve ser maior que zero.", HttpStatus.BAD_REQUEST);

        if (request.custoUnitario() == null || request.custoUnitario().signum() < 0)
            throw new BusinessException("Custo unitário inválido.", HttpStatus.BAD_REQUEST);

        Product product = findByProductIdLock(productId);

        int estoqueAtual = product.getQuantidadeEstoque();
        int novoEstoque = estoqueAtual + request.quantidade();

        BigDecimal valorAtual = product.getCustoMedio().multiply(BigDecimal.valueOf(estoqueAtual));
        BigDecimal valorEntrada = request.custoUnitario().multiply(BigDecimal.valueOf(request.quantidade()));

        product.setCustoMedio(valorAtual.add(valorEntrada).divide(BigDecimal.valueOf(novoEstoque), 2, RoundingMode.HALF_UP));
        product.setQuantidadeEstoque(novoEstoque);

        return mapper.fromEntity(repository.save(product));
    }

    @Transactional
    public void delete(Long productId) {
        repository.delete(findByProductIdLock(productId));
    }

    public ProductResponse findById(Long productId) {
        return mapper.fromEntity(findByProductId(productId));
    }

    public PageResponse<ProductResponse> listAll(Pageable pageable) {
        return PageResponse.from(repository.findAll(pageable).map(mapper::fromEntity));
    }

    private Product findByProductId(Long productId) {
        return repository.findById(productId).orElseThrow(() -> new NotFoundException("Produto nao encotrado."));
    }

    private Product findByProductIdLock(Long productId) {
        return repository.findByIdForUpdate(productId).orElseThrow(() -> new NotFoundException("Produto nao encotrado."));
    }
}
