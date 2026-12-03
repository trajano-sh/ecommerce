package br.com.erp.ecommerce.modules.sale.repository;

import br.com.erp.ecommerce.modules.sale.domain.Sale;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaleRepository extends JpaRepository<Sale, Long> {
    boolean existsByCodigoPedidoExterno(String codigoPedidoExterno);
}
