package br.com.erp.ecommerce.modules.purchase.repository;

import br.com.erp.ecommerce.modules.purchase.domain.PurchaseItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseItemRepository extends JpaRepository<PurchaseItem, Long> {
}
