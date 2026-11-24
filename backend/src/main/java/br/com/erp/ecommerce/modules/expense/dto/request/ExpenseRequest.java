package br.com.erp.ecommerce.modules.expense.dto.request;

import br.com.erp.ecommerce.modules.expense.domain.enums.CategoryEnum;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseRequest(
        @NotBlank(message = "A descrição do gasto é obrigatória")
        @Size(max = 150, message = "A descrição deve ter no máximo 150 caracteres")
        String descricao,

        @NotNull(message = "A categoria do gasto é obrigatória")
        CategoryEnum categoria,

        @NotNull(message = "O valor do gasto é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor do gasto deve ser maior que zero")
        BigDecimal valor,

        @NotNull(message = "A data do gasto é obrigatória")
        @PastOrPresent(message = "A data do gasto não pode ser no futuro")
        LocalDate dataGasto
) {
}
