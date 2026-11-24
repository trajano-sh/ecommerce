package br.com.erp.ecommerce.modules.product.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductUpdateRequest(
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")
        String nome,

        @Size(max = 60, message = "O SKU deve ter no máximo 60 caracteres")
        String sku,

        @DecimalMin(value = "0.01", message = "O preço de venda deve ser maior que zero")
        BigDecimal precoVenda,

        @PositiveOrZero(message = "O custo unitario não pode ser negativo")
        BigDecimal custoUnitario,

        @PositiveOrZero(message = "A quantidade em estoque não pode ser negativa")
        Integer quantidadeEstoque
) {
}
