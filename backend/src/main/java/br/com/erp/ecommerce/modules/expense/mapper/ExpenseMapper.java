package br.com.erp.ecommerce.modules.expense.mapper;

import br.com.erp.ecommerce.modules.expense.domain.Expense;
import br.com.erp.ecommerce.modules.expense.dto.request.ExpenseRequest;
import br.com.erp.ecommerce.modules.expense.dto.request.ExpenseUpdateRequest;
import br.com.erp.ecommerce.modules.expense.dto.response.ExpenseResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ExpenseMapper {
    public Expense toEntity(ExpenseRequest request) {
        Expense expense = new Expense();
        expense.setDescricao(request.descricao());
        expense.setCategoria(request.categoria());
        expense.setValor(request.valor());
        expense.setDataGasto(request.dataGasto());
        return expense;
    }

    public List<Expense> toEntity(List<ExpenseRequest> requests) {
        return requests.stream().map(this::toEntity).toList();
    }

    public Expense updateEntity(Expense expense, ExpenseUpdateRequest request) {
        if (request.descricao() != null) expense.setDescricao(request.descricao());

        if (request.categoria() != null) expense.setCategoria(request.categoria());

        if (request.valor() != null) expense.setValor(request.valor());

        if (request.dataGasto() != null) expense.setDataGasto(request.dataGasto());

        return expense;
    }

    public ExpenseResponse fromEntity(Expense expense) {
        return new ExpenseResponse(expense.getId(), expense.getDescricao(), expense.getCategoria(), expense.getValor(), expense.getDataGasto());
    }

    public List<ExpenseResponse> fromEntity(List<Expense> expenses) {
        return expenses.stream().map(this::fromEntity).toList();
    }
}
