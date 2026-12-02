package br.com.erp.ecommerce.modules.sale.repository;

import br.com.erp.ecommerce.modules.sale.domain.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface SaleRepository extends JpaRepository<Sale, Long> {
    @Query("""
    SELECT COALESCE(SUM(s.valorBruto), 0)
    FROM Sale s
    WHERE (:inicio IS NULL OR s.dataVenda >= :inicio)
      AND (:fim IS NULL OR s.dataVenda <= :fim)
""")
    BigDecimal sumValorTotal(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    boolean existsByCodigoPorPedidoExterno(String codigoPorPedidoExterno);
}
