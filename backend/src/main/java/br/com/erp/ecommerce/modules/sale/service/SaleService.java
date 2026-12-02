package br.com.erp.ecommerce.modules.sale.service;

import br.com.erp.ecommerce.core.exception.BusinessException;
import br.com.erp.ecommerce.core.exception.NotFoundException;
import br.com.erp.ecommerce.core.util.PageResponse;
import br.com.erp.ecommerce.modules.product.domain.Product;
import br.com.erp.ecommerce.modules.product.repository.ProductRepository;
import br.com.erp.ecommerce.modules.sale.domain.Sale;
import br.com.erp.ecommerce.modules.sale.domain.SaleItem;
import br.com.erp.ecommerce.modules.sale.domain.enums.SaleStatusEnum;
import br.com.erp.ecommerce.modules.sale.dto.request.SaleItemRequest;
import br.com.erp.ecommerce.modules.sale.dto.request.SaleRequest;
import br.com.erp.ecommerce.modules.sale.dto.request.SaleUpdateRequest;
import br.com.erp.ecommerce.modules.sale.dto.response.SaleResponse;
import br.com.erp.ecommerce.modules.sale.mapper.SaleItemMapper;
import br.com.erp.ecommerce.modules.sale.mapper.SaleMapper;
import br.com.erp.ecommerce.modules.sale.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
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
        if (saleRepository.existsByCodigoPorPedidoExterno(request.codigoPorPedidoExterno()))
            throw new BusinessException("Já existe uma venda com esse código de pedido externo.", HttpStatus.CONFLICT);

        Sale sale = mapper.toEntity(request);
        boolean baixaEstoque = reservaEstoque(sale.getStatus());

        request.itens().stream().sorted(Comparator.comparing(SaleItemRequest::productId)).forEach(item -> addItem(sale, item.productId(), item, baixaEstoque));

        return mapper.fromEntity(saleRepository.save(sale));
    }

    @Transactional
    public SaleResponse update(Long saleId, SaleUpdateRequest request) {
        Sale sale = findBySaleId(saleId);

        String novoCodigo = request.codigoPorPedidoExterno();
        if (novoCodigo != null && !novoCodigo.equals(sale.getCodigoPorPedidoExterno()) && saleRepository.existsByCodigoPorPedidoExterno(novoCodigo))
            throw new BusinessException("Já existe uma venda com esse código de pedido externo.", HttpStatus.CONFLICT);

        boolean reservavaEstoque = reservaEstoque(sale.getStatus());
        mapper.updateEntity(sale, request);
        boolean reservaEstoque = reservaEstoque(sale.getStatus());

        if (reservavaEstoque && !reservaEstoque) {
            devolverEstoque(sale);
        } else if (!reservavaEstoque && reservaEstoque) {
            baixarEstoque(sale);
        }

        return mapper.fromEntity(sale);
    }

    @Transactional
    public SaleResponse addSaleItem(Long saleId, Long productId, SaleItemRequest request) {
        if (request.productId() != null && !request.productId().equals(productId))
            throw new BusinessException("O produto do corpo da requisição difere do produto da URL.", HttpStatus.BAD_REQUEST);

        Sale sale = findBySaleId(saleId);
        addItem(sale, productId, request, reservaEstoque(sale.getStatus()));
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

        if (reservaEstoque(sale.getStatus())) {
            devolverEstoque(sale);
        }

        saleRepository.delete(sale);
    }

    private void addItem(Sale sale, Long productId, SaleItemRequest itemRequest, boolean baixaEstoque) {
        Product product = findProductForUpdate(productId);

        if (!Boolean.TRUE.equals(product.getAtivo()))
            throw new BusinessException("Produto inativo não pode ser vendido: " + product.getNome(), HttpStatus.BAD_REQUEST);

        if (baixaEstoque) {
            product.downStock(itemRequest.quantidade());
        }
        SaleItem item = saleItemMapper.toEntity(itemRequest, sale, product);
        item.setCustoUnitario(product.getCustoMedio());
        item.calcularTotais();

        sale.addItem(item);
    }

    private void baixarEstoque(Sale sale) {
        itensOrdenadosPorProduto(sale).forEach(item -> findProductForUpdate(item.getProduct().getId()).downStock(item.getQuantidade()));
    }

    private void devolverEstoque(Sale sale) {
        itensOrdenadosPorProduto(sale).forEach(item -> findProductForUpdate(item.getProduct().getId()).returnStock(item.getQuantidade()));
    }

    private java.util.List<SaleItem> itensOrdenadosPorProduto(Sale sale) {
        return sale.getItems().stream().sorted(Comparator.comparing((SaleItem item) -> item.getProduct().getId())).toList();
    }

    private boolean reservaEstoque(SaleStatusEnum status) {
        return status != SaleStatusEnum.CANCELADO;
    }

    private Product findProductForUpdate(Long productId) {
        return productRepository.findByIdForUpdate(productId).orElseThrow(() -> new NotFoundException("Produto não encontrado: " + productId));
    }

    private Sale findBySaleId(Long saleId) {
        return saleRepository.findById(saleId).orElseThrow(() -> new NotFoundException("Venda não encontrada."));
    }
}