package br.com.erp.ecommerce.modules.purchase.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record PurchaseRequest(
        @Size(max = 255, message = "O fornecedor deve ter no máximo 255 caracteres.")
        String fornecedor,

        @Size(max = 100, message = "O número da nota deve ter no máximo 100 caracteres.")
        String numeroNota,

        @NotNull(message = "A data da compra é obrigatória.")
        @PastOrPresent(message = "A data da compra não pode estar no futuro.")
        LocalDateTime dataCompra,

        @NotNull(message = "O valor do frete é obrigatório.")
        @DecimalMin(value = "0.00", message = "O valor do frete não pode ser negativo.")
        BigDecimal valorFrete,

        @NotNull(message = "O valor total é obrigatório.")
        @DecimalMin(value = "0.01", message = "O valor total deve ser maior que zero.")
        BigDecimal valorTotal,

        @NotNull(message = "A lista de itens é obrigatória.")
        @NotEmpty(message = "A compra deve conter ao menos um item.")
        @Valid
        List<PurchaseItemRequest> itens
) {
}
