package br.com.erp.ecommerce.modules.expense.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PartnerProjection(
        Long socioId,
        String socio,
        BigDecimal investido,
        Long quantidadeLancamentos,
        BigDecimal maiorDespesa,
        LocalDate ultimoLancamento
) {}
