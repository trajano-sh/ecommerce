package br.com.erp.ecommerce.modules.purchase.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PurchaseItemRequest(
        @NotNull(message = "O ID do produto é obrigatório.")
        Long produtoId,

        @NotNull(message = "A quantidade é obrigatória.")
        @Positive(message = "A quantidade deve ser maior que zero.")
        Integer quantidade,

        @NotNull(message = "O custo unitário é obrigatório.")
        @DecimalMin(value = "0.01", message = "O custo unitário deve ser maior que zero.")
        BigDecimal custoUnitario
) {
}
