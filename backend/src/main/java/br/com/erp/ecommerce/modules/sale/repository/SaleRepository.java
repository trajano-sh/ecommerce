package br.com.erp.ecommerce.modules.sale.repository;

import br.com.erp.ecommerce.modules.sale.domain.Sale;
import br.com.erp.ecommerce.modules.sale.domain.enums.SaleStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Long> {
    boolean existsByCodigoPedidoExterno(String codigoPedidoExterno);

    @Query("""
            select s.status as status,
                   sum(s.valorBruto) as bruto,
                   sum(s.taxaMarketplace) as taxa,
                   sum(s.custoFreteVendedor) as frete,
                   count(s) as quantidade
            from Sale s
            where s.dataVenda between :inicio and :fim
            group by s.status
            """)
    List<SaleTotals> totalsByStatus(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    interface SaleTotals {
        SaleStatusEnum getStatus();

        BigDecimal getBruto();

        BigDecimal getTaxa();

        BigDecimal getFrete();

        long getQuantidade();
    }
}
