package br.com.erp.ecommerce.modules.sale.domain;

import br.com.erp.ecommerce.core.persistence.AuditableEntity;
import br.com.erp.ecommerce.modules.sale.domain.enums.SaleChannelEnum;
import br.com.erp.ecommerce.modules.sale.domain.enums.SaleStatusEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sales")
public class Sale extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String descricao;

    @Column(nullable = false)
    private Integer quantidade = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SaleChannelEnum canal;

    @Column(name = "codigo_pedido_externo", unique = true)
    private String codigoPedidoExterno;

    @Column(name = "nome_comprador")
    private String nomeComprador;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SaleStatusEnum status;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorBruto;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal taxaMarketplace = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal custoFreteVendedor = BigDecimal.ZERO;

    @Column(nullable = false)
    private LocalDate dataVenda;

    public BigDecimal getValorLiquido() {
        return valorBruto
                .subtract(taxaMarketplace)
                .subtract(custoFreteVendedor);
    }
}