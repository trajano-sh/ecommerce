package br.com.erp.ecommerce.modules.sale.mapper;

import br.com.erp.ecommerce.modules.product.domain.Product;
import br.com.erp.ecommerce.modules.sale.domain.Sale;
import br.com.erp.ecommerce.modules.sale.domain.SaleItem;
import br.com.erp.ecommerce.modules.sale.dto.request.SaleItemRequest;
import br.com.erp.ecommerce.modules.sale.dto.response.SaleItemResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class SaleItemMapper {

    public SaleItem toEntity(SaleItemRequest request, Sale sale, Product product) {
        SaleItem saleItem = new SaleItem();
        BigDecimal quantidade = BigDecimal.valueOf(request.quantidade());
        BigDecimal custoUnitario = product.getCustoMedio();
        BigDecimal subtotal = request.precoUnitario().multiply(quantidade);
        BigDecimal custoTotal = custoUnitario.multiply(quantidade);
        saleItem.setSale(sale);
        saleItem.setCustoUnitario(custoUnitario);
        saleItem.setSubtotal(subtotal);
        saleItem.setCustoTotal(custoTotal);
        saleItem.setProduct(product);
        saleItem.setQuantidade(request.quantidade());
        saleItem.setPrecoUnitario(request.precoUnitario());
        return saleItem;
    }

    public SaleItemResponse fromEntity(SaleItem saleItem) {
        return new SaleItemResponse(saleItem.getId(), saleItem.getSale().getId(), saleItem.getProduct().getId(), saleItem.getQuantidade(), saleItem.getPrecoUnitario(), saleItem.getCustoUnitario(), saleItem.getSubtotal(), saleItem.getCustoTotal());
    }

    public List<SaleItemResponse> fromEntity(List<SaleItem> saleItems) {
        if (saleItems == null || saleItems.isEmpty()) {
            return List.of();
        }
        return saleItems.stream().map(this::fromEntity).toList();
    }
}
