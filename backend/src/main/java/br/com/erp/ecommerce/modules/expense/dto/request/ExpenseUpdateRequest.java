package br.com.erp.ecommerce.modules.expense.dto.request;

import br.com.erp.ecommerce.modules.expense.domain.enums.CategoryEnum;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseUpdateRequest(
        @Size(max = 150, message = "A descrição deve ter no máximo 150 caracteres")
        String descricao,

        CategoryEnum categoria,

        @DecimalMin(value = "0.01", message = "O valor do gasto deve ser maior que zero")
        BigDecimal valor,

        @PastOrPresent(message = "A data do gasto não pode ser no futuro")
        LocalDate dataGasto
) {
}
