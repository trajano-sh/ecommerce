package br.com.erp.ecommerce.modules.product.domain;

import br.com.erp.ecommerce.core.exception.BadRequestException;
import br.com.erp.ecommerce.core.persistence.AuditableEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "products")
public class Product extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "sku", unique = true)
    private String sku;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal precoVenda;

    @Column(name = "custo_medio", precision = 12, scale = 2, nullable = false)
    private BigDecimal custoMedio;

    @Column(name = "quantidade_estoque", nullable = false)
    private Integer quantidadeEstoque;

    @Column(name = "ativo")
    private Boolean ativo = true;

    public void downStock(int quantity) {
        if (quantity <= 0) throw new BadRequestException("Quantidade nao pode ser menor que zero");
        if (quantidadeEstoque < quantity) throw new BadRequestException("Estoque insuficiente.");
        quantidadeEstoque -= quantity;
    }

    public void returnStock(int quantidade) {
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        quantidadeEstoque += quantidade;
    }

    public void addStock(int quantity) {
        if (quantity <= 0) throw new BadRequestException("Quantidade nao pode ser menor que zero");
        quantidadeEstoque += quantity;
    }
}
