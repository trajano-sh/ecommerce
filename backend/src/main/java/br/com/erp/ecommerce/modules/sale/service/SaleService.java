package br.com.erp.ecommerce.modules.sale.service;

import br.com.erp.ecommerce.core.exception.NotFoundException;
import br.com.erp.ecommerce.core.util.PageResponse;
import br.com.erp.ecommerce.modules.product.domain.Product;
import br.com.erp.ecommerce.modules.product.repository.ProductRepository;
import br.com.erp.ecommerce.modules.sale.domain.Sale;
import br.com.erp.ecommerce.modules.sale.domain.SaleItem;
import br.com.erp.ecommerce.modules.sale.dto.request.SaleItemRequest;
import br.com.erp.ecommerce.modules.sale.dto.request.SaleRequest;
import br.com.erp.ecommerce.modules.sale.dto.request.SaleUpdateRequest;
import br.com.erp.ecommerce.modules.sale.dto.response.SaleResponse;
import br.com.erp.ecommerce.modules.sale.mapper.SaleItemMapper;
import br.com.erp.ecommerce.modules.sale.mapper.SaleMapper;
import br.com.erp.ecommerce.modules.sale.repository.SaleItemRepository;
import br.com.erp.ecommerce.modules.sale.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SaleService {

    private final SaleRepository saleRepository;
    private final SaleItemRepository saleItemRepository;
    private final ProductRepository productRepository;
    private final SaleMapper mapper;
    private final SaleItemMapper saleItemMapper;

    @Transactional
    public SaleResponse create(SaleRequest request) {
        Sale sale = mapper.toEntity(request);

        for (SaleItemRequest itemRequest : request.itens()) {
            Product product = productRepository.findById(itemRequest.productId()).orElseThrow(() -> new NotFoundException("Produto não encontrado: " + itemRequest.productId()));

            if (product.getQuantidadeEstoque() < itemRequest.quantidade()) {
                throw new IllegalArgumentException("Estoque insuficiente para o produto: " + product.getNome());
            }
            BigDecimal custoUnitario = product.getCustoMedio();

            SaleItem item = saleItemMapper.toEntity(itemRequest, sale, product);
            item.setCustoUnitario(custoUnitario);
            item.calcularTotais();

            sale.addItem(item);

            product.setQuantidadeEstoque(product.getQuantidadeEstoque() - itemRequest.quantidade());
        }

        Sale savedSale = saleRepository.save(sale);
        return mapper.fromEntity(savedSale);
    }

    @Transactional
    public SaleResponse update(Long saleId, SaleUpdateRequest request) {
        Sale sale = findBySaleId(saleId);
        mapper.updateEntity(sale, request);
        saleRepository.save(sale);
        return mapper.fromEntity(sale);
    }

    @Transactional
    public SaleResponse addSaleItem(Long saleId, Long productId, SaleItemRequest request) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new NotFoundException("Produto não encontrado."));

        Sale sale = findBySaleId(saleId);

        if (product.getQuantidadeEstoque() < request.quantidade())
            throw new IllegalArgumentException("Estoque insuficiente para o produto: " + product.getNome());

        SaleItem saleItem = saleItemMapper.toEntity(request, sale, product);

        sale.addItem(saleItem);
        product.setQuantidadeEstoque(product.getQuantidadeEstoque() - request.quantidade());

        if (sale.getValorBruto() != null) sale.setValorBruto(sale.getValorBruto().add(saleItem.getSubtotal()));


        Sale savedSale = saleRepository.save(sale);
        return mapper.fromEntity(savedSale);
    }

    public PageResponse<SaleResponse> listAll(Pageable pageable) {
        return PageResponse.from(saleRepository.findAll(pageable).map(mapper::fromEntity));
    }

    public SaleResponse findById(Long saleId) {
        return mapper.fromEntity(findBySaleId(saleId));
    }

    @Transactional
    public void delete(Long saleId) {
        Sale sale = findBySaleId(saleId);

        for (SaleItem item : sale.getItems()) {
            Product product = item.getProduct();
            product.setQuantidadeEstoque(product.getQuantidadeEstoque() + item.getQuantidade());
        }

        saleRepository.delete(sale);
    }

    private Sale findBySaleId(Long saleId) {
        return saleRepository.findById(saleId).orElseThrow(() -> new NotFoundException("Venda não encontrada."));
    }
}
