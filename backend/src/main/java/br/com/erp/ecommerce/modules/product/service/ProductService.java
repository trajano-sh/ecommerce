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

    private static final int CUSTO_SCALE = 2;

    private final ProductRepository repository;
    private final ProductMapper mapper;

    @Transactional
    public ProductResponse create(ProductRequest request) {
        String sku = normalizeSku(request.sku());

        if (repository.existsBySku(sku))
            throw new BusinessException("Código SKU já existe no banco de dados.", HttpStatus.CONFLICT);

        int estoqueInicial = request.quantidadeEstoque() != null ? request.quantidadeEstoque() : 0;

        if (estoqueInicial > 0 && request.custoUnitario() == null)
            throw new BusinessException("Informe o custo unitário ao cadastrar um produto com estoque inicial.", HttpStatus.BAD_REQUEST);

        Product product = mapper.toEntity(request);
        product.setSku(sku);
        product.setQuantidadeEstoque(estoqueInicial);
        product.setCustoMedio(estoqueInicial > 0
                ? request.custoUnitario().setScale(CUSTO_SCALE, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(CUSTO_SCALE));

        return mapper.fromEntity(repository.save(product));
    }

    public ProductResponse findBySku(String sku) {
        Product product = repository.findBySku(normalizeSku(sku));
        if (product == null)
            throw new NotFoundException("Produto não encontrado para o SKU informado.");
        return mapper.fromEntity(product);
    }

    @Transactional
    public ProductResponse update(Long productId, ProductUpdateRequest request) {
        Product product = findByProductIdLock(productId);

        if (request.sku() != null) {
            String novoSku = normalizeSku(request.sku());
            if (!novoSku.equals(product.getSku()) && repository.existsBySku(novoSku))
                throw new BusinessException("Código SKU já existe no banco de dados.", HttpStatus.CONFLICT);
        }

        mapper.updateEntity(product, request);
        if (request.sku() != null) product.setSku(normalizeSku(request.sku()));

        return mapper.fromEntity(repository.save(product));
    }

    @Transactional
    public ProductResponse registerEntry(Long productId, StockEntryRequest request) {
        if (request.quantidade() == null || request.quantidade() <= 0)
            throw new BusinessException("Quantidade deve ser maior que zero.", HttpStatus.BAD_REQUEST);

        if (request.custoUnitario() == null || request.custoUnitario().signum() < 0)
            throw new BusinessException("Custo unitário inválido.", HttpStatus.BAD_REQUEST);

        Product product = findByProductIdLock(productId);

        if (!Boolean.TRUE.equals(product.getAtivo()))
            throw new BusinessException("Produto inativo não pode receber entrada de estoque.", HttpStatus.BAD_REQUEST);

        int estoqueAtual = product.getQuantidadeEstoque();
        int novoEstoque = Math.addExact(estoqueAtual, request.quantidade());

        BigDecimal valorAtual = product.getCustoMedio().multiply(BigDecimal.valueOf(estoqueAtual));
        BigDecimal valorEntrada = request.custoUnitario().multiply(BigDecimal.valueOf(request.quantidade()));

        product.setCustoMedio(valorAtual.add(valorEntrada)
                .divide(BigDecimal.valueOf(novoEstoque), CUSTO_SCALE, RoundingMode.HALF_UP));
        product.setQuantidadeEstoque(novoEstoque);

        return mapper.fromEntity(repository.save(product));
    }

    @Transactional
    public void revertEntry(Long productId, int quantidade, BigDecimal custoUnitario) {
        Product product = findByProductIdLock(productId);

        int estoqueAtual = product.getQuantidadeEstoque();
        if (estoqueAtual < quantidade)
            throw new BusinessException("Não é possível desfazer a entrada do produto \"" + product.getNome()
                    + "\": parte do estoque já foi vendida.", HttpStatus.CONFLICT);

        int restante = estoqueAtual - quantidade;
        if (restante > 0) {
            BigDecimal valorRestante = product.getCustoMedio().multiply(BigDecimal.valueOf(estoqueAtual))
                    .subtract(custoUnitario.multiply(BigDecimal.valueOf(quantidade)));
            product.setCustoMedio(valorRestante.max(BigDecimal.ZERO)
                    .divide(BigDecimal.valueOf(restante), CUSTO_SCALE, RoundingMode.HALF_UP));
        }
        product.setQuantidadeEstoque(restante);
        repository.save(product);
    }

    @Transactional
    public void delete(Long productId) {
        Product product = findByProductIdLock(productId);
        product.setAtivo(false);
        repository.save(product);
    }

    public ProductResponse findById(Long productId) {
        return mapper.fromEntity(findByProductId(productId));
    }

    public PageResponse<ProductResponse> listAll(Pageable pageable) {
        return PageResponse.from(repository.findAll(pageable).map(mapper::fromEntity));
    }

    private String normalizeSku(String sku) {
        return sku == null ? null : sku.trim();
    }

    private Product findByProductId(Long productId) {
        return repository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Produto não encontrado."));
    }

    private Product findByProductIdLock(Long productId) {
        return repository.findByIdForUpdate(productId)
                .orElseThrow(() -> new NotFoundException("Produto não encontrado."));
    }
}