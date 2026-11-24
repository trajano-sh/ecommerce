package br.com.erp.ecommerce.modules.expense.repository;

import br.com.erp.ecommerce.modules.expense.domain.Expense;
import br.com.erp.ecommerce.modules.expense.dto.response.ExpenseStatisticsProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    @Query("""
        SELECT
            COALESCE(SUM(e.valor), 0) AS sum,
            COALESCE(AVG(e.valor), 0) AS avg,
            MIN(e.valor) AS min,
            MAX(e.valor) AS max
        FROM Expense e
        """)
    ExpenseStatisticsProjection getStatistics();
}
