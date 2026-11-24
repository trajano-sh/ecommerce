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
import java.util.ArrayList;
import java.util.List;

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

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private SaleChannelEnum canal;

    @Column(unique = true, name = "codigo_por_pedido_externo")
    private String codigoPorPedidoExterno;

    @Column(name = "nome_comprador")
    private String nomeComprador;

    @Enumerated(EnumType.STRING)
    private SaleStatusEnum status;

    @Column(nullable = false, precision = 12,scale =2)
    private BigDecimal valorBruto;

    @Column(nullable = false, precision = 12,scale = 2)
    private BigDecimal taxaMarketplace;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal custoFreteVendedor;

    @Column(nullable = false)
    private LocalDate dataVenda;

    @OneToMany(mappedBy = "sale",cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SaleItem> items = new ArrayList<>();

    public void addItem(SaleItem item){
        items.add(item);
        item.setSale(this);
    }

    public void deleteItem(SaleItem item){
        items.remove(item);
        item.setSale(null);
    }

}
