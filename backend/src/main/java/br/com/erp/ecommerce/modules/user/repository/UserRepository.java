package br.com.erp.ecommerce.modules.user.repository;

import br.com.erp.ecommerce.modules.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;

public interface UserRepository extends JpaRepository<User, Long> {
    UserDetails findByEmail(String email);
    boolean existsByEmail(String email);
}
