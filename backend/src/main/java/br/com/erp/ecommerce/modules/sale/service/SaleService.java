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
import br.com.erp.ecommerce.modules.sale.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final SaleMapper mapper;
    private final SaleItemMapper saleItemMapper;

    @Transactional
    public SaleResponse create(SaleRequest request) {
        Sale sale = mapper.toEntity(request);

        request.itens().stream().sorted(Comparator.comparing(SaleItemRequest::productId)).forEach(item -> addItem(sale, item.productId(), item));

        return mapper.fromEntity(saleRepository.save(sale));
    }

    @Transactional
    public SaleResponse update(Long saleId, SaleUpdateRequest request) {
        Sale sale = findBySaleId(saleId);
        mapper.updateEntity(sale, request);
        return mapper.fromEntity(sale);
    }

    @Transactional
    public SaleResponse addSaleItem(Long saleId, Long productId, SaleItemRequest request) {
        Sale sale = findBySaleId(saleId);
        addItem(sale, productId, request);
        return mapper.fromEntity(saleRepository.save(sale));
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

        sale.getItems().stream().sorted(Comparator.comparing((SaleItem item) -> item.getProduct().getId())).forEach(item -> findProductForUpdate(item.getProduct().getId()).returnStock(item.getQuantidade()));

        saleRepository.delete(sale);
    }

    private void addItem(Sale sale, Long productId, SaleItemRequest itemRequest) {
        Product product = findProductForUpdate(productId);
        product.downStock(itemRequest.quantidade());

        SaleItem item = saleItemMapper.toEntity(itemRequest, sale, product);
        item.setCustoUnitario(product.getCustoMedio());
        item.calcularTotais();

        sale.addItem(item);
    }

    private Product findProductForUpdate(Long productId) {
        return productRepository.findByIdForUpdate(productId).orElseThrow(() -> new NotFoundException("Produto não encontrado: " + productId));
    }

    private Sale findBySaleId(Long saleId) {
        return saleRepository.findById(saleId).orElseThrow(() -> new NotFoundException("Venda não encontrada."));
    }
}
