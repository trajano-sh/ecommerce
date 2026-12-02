package br.com.erp.ecommerce.modules.purchase.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PurchaseUpdateRequest(
        @Size(max = 255, message = "O fornecedor deve ter no máximo 255 caracteres.")
        String fornecedor,

        @Size(max = 100, message = "O número da nota deve ter no máximo 100 caracteres.")
        String numeroNota,

        @PastOrPresent(message = "A data da compra não pode estar no futuro.")
        LocalDateTime dataCompra,

        @DecimalMin(value = "0.00", message = "O valor do frete não pode ser negativo.")
        @Digits(integer = 10, fraction = 2, message = "O valor do frete deve ter no máximo 2 casas decimais.")
        BigDecimal valorFrete
) {
}