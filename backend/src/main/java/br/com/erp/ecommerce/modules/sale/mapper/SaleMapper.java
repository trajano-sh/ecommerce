package br.com.erp.ecommerce.modules.sale.mapper;

import br.com.erp.ecommerce.modules.sale.domain.Sale;
import br.com.erp.ecommerce.modules.sale.dto.request.SaleRequest;
import br.com.erp.ecommerce.modules.sale.dto.request.SaleUpdateRequest;
import br.com.erp.ecommerce.modules.sale.dto.response.SaleResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class SaleMapper {

    public Sale toEntity(SaleRequest request) {
        Sale sale = new Sale();
        sale.setDescricao(request.descricao().trim());
        sale.setQuantidade(request.quantidade());
        sale.setCanal(request.canal());
        sale.setCodigoPedidoExterno(blankToNull(request.codigoPedidoExterno()));
        sale.setNomeComprador(request.nomeComprador());
        sale.setStatus(request.status());
        sale.setValorBruto(request.valorBruto());
        sale.setTaxaMarketplace(zeroIfNull(request.taxaMarketplace()));
        sale.setCustoFreteVendedor(zeroIfNull(request.custoFreteVendedor()));
        sale.setDataVenda(request.dataVenda());
        return sale;
    }

    public void updateEntity(Sale sale, SaleUpdateRequest request) {
        if (request.descricao() != null) sale.setDescricao(request.descricao().trim());
        if (request.quantidade() != null) sale.setQuantidade(request.quantidade());
        if (request.canal() != null) sale.setCanal(request.canal());
        if (request.codigoPedidoExterno() != null)
            sale.setCodigoPedidoExterno(blankToNull(request.codigoPedidoExterno()));
        if (request.nomeComprador() != null) sale.setNomeComprador(request.nomeComprador());
        if (request.status() != null) sale.setStatus(request.status());
        if (request.valorBruto() != null) sale.setValorBruto(request.valorBruto());
        if (request.taxaMarketplace() != null) sale.setTaxaMarketplace(request.taxaMarketplace());
        if (request.custoFreteVendedor() != null) sale.setCustoFreteVendedor(request.custoFreteVendedor());
        if (request.dataVenda() != null) sale.setDataVenda(request.dataVenda());
    }

    public SaleResponse fromEntity(Sale sale) {
        return new SaleResponse(
                sale.getId(),
                sale.getDescricao(),
                sale.getQuantidade(),
                sale.getCodigoPedidoExterno(),
                sale.getCanal(),
                sale.getNomeComprador(),
                sale.getStatus(),
                sale.getValorBruto(),
                sale.getTaxaMarketplace(),
                sale.getCustoFreteVendedor(),
                sale.getValorLiquido(),
                sale.getDataVenda()
        );
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}