package br.com.erp.ecommerce.modules.expense.service;

import br.com.erp.ecommerce.core.exception.NotFoundException;
import br.com.erp.ecommerce.core.util.PageResponse;
import br.com.erp.ecommerce.modules.expense.domain.Expense;
import br.com.erp.ecommerce.modules.expense.dto.request.ExpenseRequest;
import br.com.erp.ecommerce.modules.expense.dto.request.ExpenseUpdateRequest;
import br.com.erp.ecommerce.modules.expense.dto.response.ExpenseResponse;
import br.com.erp.ecommerce.modules.expense.dto.response.ExpenseStatisticsProjection;
import br.com.erp.ecommerce.modules.expense.dto.response.ExpenseStatisticsResponse;
import br.com.erp.ecommerce.modules.expense.mapper.ExpenseMapper;
import br.com.erp.ecommerce.modules.expense.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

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

    public ExpenseStatisticsResponse getStatistics(){
        ExpenseStatisticsProjection statistics = repository.getStatistics();
        return new ExpenseStatisticsResponse(
                normalizeScale(statistics.getSum()),
                normalizeScale(statistics.getAvg()),
                normalizeScale(statistics.getMin()),
                normalizeScale(statistics.getMax())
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
        return repository.findById(expenseId)
                .orElseThrow(() -> new NotFoundException("Gasto não encontrado."));
    }

    private BigDecimal normalizeScale(BigDecimal value) {
        if (value == null){
            return null;
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
