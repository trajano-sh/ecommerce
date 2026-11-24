package br.com.erp.ecommerce.modules.product.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "O nome do produto é obrigatório")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")
        String nome,

        @NotBlank(message = "O SKU é obrigatório")
        @Size(max = 60, message = "O SKU deve ter no máximo 60 caracteres")
        String sku,

        @NotNull(message = "O preço de venda é obrigatório")
        @DecimalMin(value = "0.01", message = "O preço de venda deve ser maior que zero")
        BigDecimal precoVenda,

        @PositiveOrZero(message = "O custo médio não pode ser negativo")
        BigDecimal custoUnitario,

        @NotNull(message = "A quantidade em estoque é obrigatória")
        @PositiveOrZero(message = "A quantidade em estoque não pode ser negativa")
        Integer quantidadeEstoque
) {
}