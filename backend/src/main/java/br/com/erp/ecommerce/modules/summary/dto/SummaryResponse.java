package br.com.erp.ecommerce.modules.summary.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SummaryResponse(
        LocalDate inicio,
        LocalDate fim,
        long quantidadeVendas,
        BigDecimal valorBruto,
        BigDecimal taxas,
        BigDecimal fretes,
        BigDecimal receitaLiquida,
        BigDecimal aReceber,
        BigDecimal freteDevolucoes,
        BigDecimal despesas,
        BigDecimal resultado
) {
}
