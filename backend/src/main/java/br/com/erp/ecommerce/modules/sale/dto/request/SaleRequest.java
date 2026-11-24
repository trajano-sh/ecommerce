package br.com.erp.ecommerce.modules.sale.dto.request;

import br.com.erp.ecommerce.modules.sale.domain.enums.SaleChannelEnum;
import br.com.erp.ecommerce.modules.sale.domain.enums.SaleStatusEnum;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record SaleRequest(
        @NotNull(message = "O canal de venda é obrigatório")
        SaleChannelEnum canal,

        @NotBlank(message = "O código do pedido externo é obrigatório")
        @Size(max = 100, message = "O código do pedido deve ter no máximo 100 caracteres")
        String codigoPorPedidoExterno,

        @Size(max = 150, message = "O nome do comprador deve ter no máximo 150 caracteres")
        String nomeComprador,

        @NotNull(message = "O status da venda é obrigatório")
        SaleStatusEnum status,

        @NotNull(message = "O valor bruto é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor bruto deve ser maior que zero")
        BigDecimal valorBruto,

        @NotNull(message = "A taxa do marketplace é obrigatória")
        @PositiveOrZero(message = "A taxa do marketplace não pode ser negativa")
        BigDecimal taxaMarketplace,

        @NotNull(message = "O custo de frete do vendedor é obrigatório")
        @PositiveOrZero(message = "O custo de frete do vendedor não pode ser negativo")
        BigDecimal custoFreteVendedor,

        @NotNull(message = "A data da venda é obrigatória")
        @PastOrPresent(message = "A data da venda não pode ser no futuro")
        LocalDate dataVenda,

        @NotEmpty(message = "A venda deve conter ao menos um item")
        @Valid
        List<SaleItemRequest> itens
) {
}