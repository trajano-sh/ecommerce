package br.com.erp.ecommerce.modules.summary.service;

import br.com.erp.ecommerce.core.exception.BusinessException;
import br.com.erp.ecommerce.modules.expense.repository.ExpenseRepository;
import br.com.erp.ecommerce.modules.sale.repository.SaleRepository;
import br.com.erp.ecommerce.modules.summary.dto.SummaryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SummaryService {

    private final SaleRepository saleRepository;
    private final ExpenseRepository expenseRepository;

    public SummaryResponse generate(LocalDate inicio, LocalDate fim) {
        LocalDate start = inicio != null ? inicio : LocalDate.of(1900, 1, 1);
        LocalDate end = fim != null ? fim : LocalDate.now();

        if (start.isAfter(end))
            throw new BusinessException("O início deve ser anterior ao fim.", HttpStatus.BAD_REQUEST);

        long count = 0;
        BigDecimal gross = BigDecimal.ZERO;
        BigDecimal fees = BigDecimal.ZERO;
        BigDecimal shipping = BigDecimal.ZERO;
        BigDecimal pending = BigDecimal.ZERO;
        BigDecimal returnShipping = BigDecimal.ZERO;

        for (var totals : saleRepository.totalsByStatus(start, end)) {
            switch (totals.getStatus()) {
                case PAGO, ENVIADO, ENTREGUE -> {
                    count += totals.getQuantidade();
                    gross = gross.add(totals.getBruto());
                    fees = fees.add(totals.getTaxa());
                    shipping = shipping.add(totals.getFrete());
                }
                case PENDENTE -> pending = totals.getBruto()
                        .subtract(totals.getTaxa())
                        .subtract(totals.getFrete());
                case DEVOLVIDO -> returnShipping = totals.getFrete();
                case CANCELADO -> { }
            }
        }

        BigDecimal revenue = gross.subtract(fees).subtract(shipping);
        BigDecimal expenses = expenseRepository.totalBetween(start, end);
        BigDecimal result = revenue.subtract(returnShipping).subtract(expenses);

        return new SummaryResponse(start, end, count, gross, fees, shipping,
                revenue, pending, returnShipping, expenses, result);
    }
}
