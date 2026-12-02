package br.com.erp.ecommerce.modules.expense.service;

import br.com.erp.ecommerce.core.exception.NotFoundException;
import br.com.erp.ecommerce.core.util.PageResponse;
import br.com.erp.ecommerce.modules.expense.domain.Expense;
import br.com.erp.ecommerce.modules.expense.dto.request.ExpenseRequest;
import br.com.erp.ecommerce.modules.expense.dto.request.ExpenseUpdateRequest;
import br.com.erp.ecommerce.modules.expense.dto.response.*;
import br.com.erp.ecommerce.modules.expense.mapper.ExpenseMapper;
import br.com.erp.ecommerce.modules.expense.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExpenseService {

    private final ExpenseRepository repository;
    private final ExpenseMapper mapper;

    @Transactional
    public ExpenseResponse create(ExpenseRequest request) {
        Expense expense = mapper.toEntity(request);
        Expense savedExpense = repository.save(expense);
        return mapper.fromEntity(savedExpense);
    }

    @Transactional
    public ExpenseResponse update(Long expenseId, ExpenseUpdateRequest request) {
        Expense expense = findExpenseById(expenseId);
        mapper.updateEntity(expense, request);
        return mapper.fromEntity(expense);
    }

    public ExpenseStatisticsResponse getStatistics() {
        ExpenseStatisticsProjection statistics = repository.getStatistics();
        return new ExpenseStatisticsResponse(normalizeScale(statistics.getSum()), normalizeScale(statistics.getAvg()), normalizeScale(statistics.getMin()), normalizeScale(statistics.getMax()));
    }

    public PartnerExpenseReportResponse gerarRelatorioSocios(LocalDate inicio, LocalDate fim) {
        boolean filtroAplicado = inicio != null && fim != null;

        List<PartnerProjection> projecoes = filtroAplicado
                ? repository.buscarDadosSociosPorPeriodo(inicio, fim)
                : repository.buscarDadosSocios();

        BigDecimal totalInvestido = projecoes.stream()
                .map(PartnerProjection::investido)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int quantidadeSocios = projecoes.size();

        long totalLancamentos = projecoes.stream()
                .map(PartnerProjection::quantidadeLancamentos)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .sum();

        BigDecimal cotaIgualitaria = quantidadeSocios > 0
                ? totalInvestido.divide(BigDecimal.valueOf(quantidadeSocios), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        List<PartnerExpenseReportResponse.PartnerItemResponse> socios = projecoes.stream()
                .map(p -> {
                    BigDecimal investido = p.investido() != null ? p.investido() : BigDecimal.ZERO;
                    long qtd = p.quantidadeLancamentos() != null ? p.quantidadeLancamentos() : 0L;

                    BigDecimal percentualGasto = totalInvestido.compareTo(BigDecimal.ZERO) > 0
                            ? investido.multiply(BigDecimal.valueOf(100))
                            .divide(totalInvestido, 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;

                    BigDecimal mediaPorLancamento = qtd > 0
                            ? investido.divide(BigDecimal.valueOf(qtd), 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;

                    BigDecimal maiorDespesa = p.maiorDespesa() != null ? p.maiorDespesa() : BigDecimal.ZERO;

                    BigDecimal diferenca = investido.subtract(cotaIgualitaria);
                    String situacao = diferenca.compareTo(BigDecimal.ZERO) > 0 ? "A_RECEBER"
                            : diferenca.compareTo(BigDecimal.ZERO) < 0 ? "A_PAGAR"
                            : "QUITADO";

                    return new PartnerExpenseReportResponse.PartnerItemResponse(
                            p.socioId(),
                            p.socio(),
                            investido,
                            percentualGasto,
                            qtd,
                            mediaPorLancamento,
                            maiorDespesa,
                            p.ultimoLancamento(),
                            new PartnerExpenseReportResponse.AcertoSocioResponse(cotaIgualitaria, diferenca, situacao)
                    );
                })
                .toList();

        BigDecimal mediaPorSocio = quantidadeSocios > 0
                ? totalInvestido.divide(BigDecimal.valueOf(quantidadeSocios), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal mediaGeralLancamento = totalLancamentos > 0
                ? totalInvestido.divide(BigDecimal.valueOf(totalLancamentos), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return new PartnerExpenseReportResponse(
                "BRL",
                new PartnerExpenseReportResponse.PeriodoResponse(inicio, fim, filtroAplicado),
                socios,
                new PartnerExpenseReportResponse.ResumoGastosResponse(
                        totalInvestido,
                        quantidadeSocios,
                        totalLancamentos,
                        mediaPorSocio,
                        mediaGeralLancamento
                )
        );
    }


    public PageResponse<ExpenseResponse> listAll(Pageable pageable) {
        return PageResponse.from(repository.findAll(pageable).map(mapper::fromEntity));
    }

    public ExpenseResponse findById(Long expenseId) {
        return mapper.fromEntity(findExpenseById(expenseId));
    }

    @Transactional
    public void delete(Long expenseId) {
        repository.delete(findExpenseById(expenseId));
    }

    private Expense findExpenseById(Long expenseId) {
        return repository.findById(expenseId).orElseThrow(() -> new NotFoundException("Gasto não encontrado."));
    }

    private BigDecimal normalizeScale(BigDecimal value) {
        if (value == null) {
            return null;
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
