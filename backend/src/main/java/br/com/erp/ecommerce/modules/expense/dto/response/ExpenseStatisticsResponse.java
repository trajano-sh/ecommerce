package br.com.erp.ecommerce.modules.expense.dto.response;

import java.math.BigDecimal;

public record ExpenseStatisticsResponse(
        BigDecimal sum,
        BigDecimal avg,
        BigDecimal min,
        BigDecimal max
) {
}
