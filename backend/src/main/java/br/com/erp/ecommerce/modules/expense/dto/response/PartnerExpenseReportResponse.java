package br.com.erp.ecommerce.modules.expense.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PartnerExpenseReportResponse(String moeda, PeriodoResponse periodo, List<PartnerItemResponse> socios,
                                           ResumoGastosResponse resumo) {
    public record PeriodoResponse(LocalDate inicio, LocalDate fim, boolean filtroAplicado) {
    }

    public record PartnerItemResponse(
            Long socioId,
            String socio,
            BigDecimal investido,
            BigDecimal percentualGasto,
            Long quantidadeLancamentos,
            BigDecimal mediaPorLancamento,
            BigDecimal maiorDespesa,
            LocalDate ultimoLancamento,
            AcertoSocioResponse acerto
    ) {
    }

    public record AcertoSocioResponse(BigDecimal cotaIgualitaria, BigDecimal diferenca, String situacao) {
    }

    public record ResumoGastosResponse(BigDecimal totalInvestido, int quantidadeSocios, long totalLancamentos,
                                       BigDecimal mediaPorSocio, BigDecimal mediaGeralLancamento) {
    }
}
