package br.com.erp.ecommerce.modules.sale.dto.response;

import java.math.BigDecimal;

public record SaleItemResponse(
        Long id,
        Long saleId,
        Long productId,
        Integer quantidade,
        BigDecimal precoUnitario,
        BigDecimal custoUnitario,
        BigDecimal subtotal,
        BigDecimal custoTotal
) {
}
