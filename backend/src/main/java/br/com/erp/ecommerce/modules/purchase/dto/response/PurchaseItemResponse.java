package br.com.erp.ecommerce.modules.purchase.dto.response;

import java.math.BigDecimal;

public record PurchaseItemResponse(
        Long id,
        Long purchaseId,
        Long productId,
        Integer quantidade,
        BigDecimal custoUnitario,
        BigDecimal subtotal
) {
}
