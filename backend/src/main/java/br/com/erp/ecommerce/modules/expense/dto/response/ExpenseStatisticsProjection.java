package br.com.erp.ecommerce.modules.expense.dto.response;

import java.math.BigDecimal;

public interface ExpenseStatisticsProjection {
    BigDecimal getSum();
    BigDecimal getAvg();
    BigDecimal getMin();
    BigDecimal getMax();
}
