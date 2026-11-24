package br.com.erp.ecommerce.modules.sale.dto.response;

import br.com.erp.ecommerce.modules.sale.domain.enums.SaleChannelEnum;
import br.com.erp.ecommerce.modules.sale.domain.enums.SaleStatusEnum;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record SaleResponse(
        Long id,
        String codigoPorPedidoExterno,
        SaleChannelEnum canal,
        String nomeComprador,
        SaleStatusEnum status,
        BigDecimal valorBruto,
        BigDecimal taxaMarketplace,
        BigDecimal custoFreteVendedor,
        LocalDate dataVenda,
        List<SaleItemResponse> itens
) {
}
