package br.com.erp.ecommerce.modules.expense.repository;

import br.com.erp.ecommerce.modules.expense.domain.Expense;
import br.com.erp.ecommerce.modules.expense.dto.response.ExpenseStatisticsProjection;
import br.com.erp.ecommerce.modules.expense.dto.response.PartnerProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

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

    @Query("""
                SELECT new br.com.erp.ecommerce.modules.expense.dto.response.PartnerProjection(
                    u.id,
                    u.nome,
                    COALESCE(SUM(e.valor), 0),
                    COUNT(e.id),
                    COALESCE(MAX(e.valor), 0),
                    MAX(e.dataGasto)
                )
                FROM User u
                LEFT JOIN Expense e ON e.criadoPor = u
                GROUP BY u.id, u.nome
            """)
    List<PartnerProjection> buscarDadosSocios();

    @Query("""
                SELECT new br.com.erp.ecommerce.modules.expense.dto.response.PartnerProjection(
                    u.id, u.nome, COALESCE(SUM(e.valor), 0), COUNT(e.id), COALESCE(MAX(e.valor), 0), MAX(e.dataGasto))
                FROM User u
                LEFT JOIN Expense e ON e.criadoPor = u
                    AND e.dataGasto >= :start
                    AND e.dataGasto <= :end
                GROUP BY u.id, u.nome
            """)
    List<PartnerProjection> buscarDadosSociosPorPeriodo(@Param("inicio") LocalDate start, @Param("fim") LocalDate end);

    @Query("""
        select coalesce(sum(e.valor), 0)
        from Expense e
        where e.dataGasto between :inicio and :fim
        """)
    BigDecimal totalBetween(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
}
