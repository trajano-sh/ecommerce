package br.com.erp.ecommerce.modules.expense.dto.response;


import br.com.erp.ecommerce.modules.expense.domain.enums.CategoryEnum;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseResponse(
        Long id,
        String descricao,
        CategoryEnum categoria,
        BigDecimal valor,
        LocalDate dataGasto
) {
}
