package br.com.erp.ecommerce.modules.sale.repository;

import br.com.erp.ecommerce.modules.sale.domain.SaleItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaleItemRepository extends JpaRepository<SaleItem, Long> {
}
