package br.com.erp.ecommerce.modules.purchase.domain;

import br.com.erp.ecommerce.core.persistence.AuditableEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Table(name = "purchases")
public class Purchase extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fornecedor;

    @Column(nullable = false)
    private String numeroNota;

    @Column(nullable = false, name = "data_compra")
    private LocalDateTime dataCompra;

    @Column(name = "valor_frete", nullable = false)
    private BigDecimal valorFrete;

    @Column(nullable = false, name = "valor_total")
    private BigDecimal valorTotal;

    @OneToMany(mappedBy = "purchase", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseItem> items = new ArrayList<>();

    public void addItem(PurchaseItem item) {
        items.add(item);
        item.setPurchase(this);
    }

    public void removeItem(PurchaseItem item) {
        items.remove(item);
        item.setPurchase(null);
    }
}
