package br.com.erp.ecommerce.modules.product.mapper;

import br.com.erp.ecommerce.modules.product.domain.Product;
import br.com.erp.ecommerce.modules.product.dto.request.ProductRequest;
import br.com.erp.ecommerce.modules.product.dto.request.ProductUpdateRequest;
import br.com.erp.ecommerce.modules.product.dto.response.ProductResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class ProductMapper {
    public Product toEntity(ProductRequest request) {
        Product product = new Product();
        product.setNome(request.nome());
        product.setSku(request.sku());
        product.setPrecoVenda(request.precoVenda());
        product.setQuantidadeEstoque(request.quantidadeEstoque());
        return product;
    }

    public ProductResponse fromEntity(Product product) {
        BigDecimal lucro = product.getPrecoVenda().subtract(product.getCustoMedio());
        BigDecimal margem = BigDecimal.ZERO;
        if (product.getPrecoVenda().compareTo(BigDecimal.ZERO) > 0) {
            margem = lucro.multiply(BigDecimal.valueOf(100)).divide(product.getPrecoVenda(), 2, RoundingMode.HALF_UP);
        }
        return new ProductResponse(product.getId(), product.getNome(), product.getSku(), product.getPrecoVenda(), product.getCustoMedio(), product.getQuantidadeEstoque(), product.getAtivo(), lucro, margem, product.getCriadoEm());
    }

    public Product updateEntity(Product product, ProductUpdateRequest request) {
        if (request.sku() != null) product.setSku(request.sku());

        if (request.nome() != null) product.setNome(request.nome());

        if (request.precoVenda() != null) product.setPrecoVenda(request.precoVenda());

        if (request.quantidadeEstoque() != null) product.setQuantidadeEstoque(request.quantidadeEstoque());
        return product;
    }
}
