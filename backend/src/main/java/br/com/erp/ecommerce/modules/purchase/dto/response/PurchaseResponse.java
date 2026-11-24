package br.com.erp.ecommerce.modules.purchase.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PurchaseResponse(
        Long id,
        String fornecedor,
        String numeroNota,
        LocalDateTime dataCompra,
        BigDecimal valorFrete,
        BigDecimal valorTotal,
        List<PurchaseItemResponse> itens
) {
}
