package br.com.erp.ecommerce.modules.product.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record StockEntryRequest(
        @NotNull(message = "Quantidade é obrigatória.")
        @Positive(message = "Quantidade deve ser maior que zero.")
        Integer quantidade,

        @NotNull(message = "Custo unitário é obrigatório.")
        @DecimalMin(value = "0.00", message = "Custo unitário não pode ser negativo.")
        @Digits(integer = 10, fraction = 4, message = "Custo unitário deve ter no máximo 4 casas decimais.")
        BigDecimal custoUnitario,

        @Size(max = 255, message = "Observação deve ter no máximo 255 caracteres.")
        String observacao
) {
}
