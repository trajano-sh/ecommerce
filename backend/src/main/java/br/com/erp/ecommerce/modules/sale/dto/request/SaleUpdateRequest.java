package br.com.erp.ecommerce.modules.sale.dto.request;

import br.com.erp.ecommerce.modules.sale.domain.enums.SaleChannelEnum;
import br.com.erp.ecommerce.modules.sale.domain.enums.SaleStatusEnum;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SaleUpdateRequest(
        @Size(max = 150, message = "A descrição deve ter no máximo 150 caracteres")
        @Pattern(regexp = "(?s).*\\S.*", message = "A descrição não pode ficar em branco")
        String descricao,

        @Positive(message = "A quantidade deve ser maior que zero")
        Integer quantidade,

        SaleChannelEnum canal,

        @Size(max = 100, message = "O código do pedido deve ter no máximo 100 caracteres")
        String codigoPedidoExterno,

        @Size(max = 150, message = "O nome do comprador deve ter no máximo 150 caracteres")
        String nomeComprador,

        SaleStatusEnum status,

        @DecimalMin(value = "0.01", message = "O valor bruto deve ser maior que zero")
        BigDecimal valorBruto,

        @PositiveOrZero(message = "A taxa do marketplace não pode ser negativa")
        BigDecimal taxaMarketplace,

        @PositiveOrZero(message = "O custo de frete do vendedor não pode ser negativo")
        BigDecimal custoFreteVendedor,

        @PastOrPresent(message = "A data da venda não pode ser no futuro")
        LocalDate dataVenda
) {
}