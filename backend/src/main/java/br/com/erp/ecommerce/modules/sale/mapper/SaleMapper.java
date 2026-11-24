package br.com.erp.ecommerce.modules.sale.mapper;

import br.com.erp.ecommerce.modules.sale.domain.Sale;
import br.com.erp.ecommerce.modules.sale.dto.request.SaleRequest;
import br.com.erp.ecommerce.modules.sale.dto.request.SaleUpdateRequest;
import br.com.erp.ecommerce.modules.sale.dto.response.SaleItemResponse;
import br.com.erp.ecommerce.modules.sale.dto.response.SaleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SaleMapper {

    private final SaleItemMapper saleItemMapper;

    public Sale toEntity(SaleRequest request) {
        Sale sale = new Sale();
        sale.setCanal(request.canal());
        sale.setCodigoPorPedidoExterno(request.codigoPorPedidoExterno());
        sale.setNomeComprador(request.nomeComprador());
        sale.setStatus(request.status());
        sale.setValorBruto(request.valorBruto());
        sale.setTaxaMarketplace(request.taxaMarketplace());
        sale.setCustoFreteVendedor(request.custoFreteVendedor());
        sale.setDataVenda(request.dataVenda());
        return sale;
    }

    public Sale updateEntity(Sale sale, SaleUpdateRequest request) {
        if (request.canal() != null) sale.setCanal(request.canal());

        if (request.codigoPorPedidoExterno() != null) sale.setCodigoPorPedidoExterno(request.codigoPorPedidoExterno());

        if (request.nomeComprador() != null) sale.setNomeComprador(request.nomeComprador());

        if (request.status() != null) sale.setStatus(request.status());

        if (request.valorBruto() != null) sale.setValorBruto(request.valorBruto());

        if (request.taxaMarketplace() != null) sale.setTaxaMarketplace(request.taxaMarketplace());

        if (request.custoFreteVendedor() != null) sale.setCustoFreteVendedor(request.custoFreteVendedor());

        if (request.dataVenda() != null) sale.setDataVenda(request.dataVenda());
        return sale;
    }

    public SaleResponse fromEntity(Sale sale) {
        List<SaleItemResponse> itens = sale.getItems() == null ? List.of() : sale.getItems().stream().map(saleItemMapper::fromEntity).toList();

        return new SaleResponse(sale.getId(), sale.getCodigoPorPedidoExterno(),sale.getCanal(), sale.getNomeComprador(), sale.getStatus(), sale.getValorBruto(), sale.getTaxaMarketplace(), sale.getCustoFreteVendedor(), sale.getDataVenda(), itens);
    }
}