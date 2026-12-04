package br.com.erp.ecommerce.modules.expense.controller;

import br.com.erp.ecommerce.core.util.PageResponse;
import br.com.erp.ecommerce.modules.expense.dto.request.ExpenseRequest;
import br.com.erp.ecommerce.modules.expense.dto.request.ExpenseUpdateRequest;
import br.com.erp.ecommerce.modules.expense.dto.response.ExpenseResponse;
import br.com.erp.ecommerce.modules.expense.dto.response.ExpenseStatisticsResponse;
import br.com.erp.ecommerce.modules.expense.dto.response.PartnerExpenseReportResponse;
import br.com.erp.ecommerce.modules.expense.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/despesas")
public class ExpenseController {
    private final ExpenseService service;

    @PostMapping
    public ResponseEntity<ExpenseResponse> create(@RequestBody @Valid ExpenseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/{expenseId}")
    public ResponseEntity<ExpenseResponse> findById(@PathVariable Long expenseId) {
        return ResponseEntity.ok(service.findById(expenseId));
    }

    @GetMapping
    public ResponseEntity<PageResponse<ExpenseResponse>> findById(@PageableDefault(sort = "dataGasto", direction = Sort.Direction.DESC, size = 20) Pageable pageable) {
        return ResponseEntity.ok(service.listAll(pageable));
    }

    @PutMapping("/{expenseId}")
    public ResponseEntity<ExpenseResponse> update(@PathVariable Long expenseId, @RequestBody @Valid ExpenseUpdateRequest request) {
        return ResponseEntity.ok(service.update(expenseId, request));
    }

    @DeleteMapping("/{expenseId}")
    public ResponseEntity<Void> delete(@PathVariable Long expenseId) {
        service.delete(expenseId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/estatisticas")
    public ResponseEntity<ExpenseStatisticsResponse> sum() {
        return ResponseEntity.ok(service.getStatistics());
    }

    @GetMapping("/sociedade")
    public ResponseEntity<PartnerExpenseReportResponse> partners(@RequestParam(required = false) LocalDate inicio, @RequestParam(required = false) LocalDate fim) {
        return ResponseEntity.ok(service.generateReport(inicio, fim));
    }
}
