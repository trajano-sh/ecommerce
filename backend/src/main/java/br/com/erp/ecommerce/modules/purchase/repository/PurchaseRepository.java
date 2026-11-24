package br.com.erp.ecommerce.modules.purchase.repository;

import br.com.erp.ecommerce.modules.purchase.domain.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
}
