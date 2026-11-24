package br.com.erp.ecommerce.modules.product.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        Long id,
        String nome,
        String sku,
        BigDecimal precoVenda,
        BigDecimal custoMedio,
        Integer quantidadeEstoque,
        Boolean  ativo,
        BigDecimal lucroUnitario,
        BigDecimal margemPercentual,
        Instant criadoEm
) {
}
