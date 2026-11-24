package br.com.erp.ecommerce.core.config;

import br.com.erp.ecommerce.modules.user.domain.User;
import br.com.erp.ecommerce.modules.user.domain.enums.UserRole;
import br.com.erp.ecommerce.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.internal.util.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class AdminConfig implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.name}")
    private String name;

    @Value("${admin.email}")
    private String email;

    @Value("${admin.password}")
    private String password;

    @Override
    public void run(String... args) {
        if (!StringUtils.hasText(email) || !StringUtils.hasText(password)) {
            log.warn("Configuração de admin inicial ignorada: admin.email ou admin.password não definidos.");
            return;
        }

        String normalizedEmail = email.trim().toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            log.debug("Usuário admin já existe para o e-mail {}.", normalizedEmail);
            return;
        }

        User admin = new User();
        admin.setNome(StringUtils.hasText(name) ? name.trim() : "Administrador");
        admin.setEmail(normalizedEmail);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setUserRole(UserRole.ADMIN);

        userRepository.save(admin);
        log.info("Usuário admin criado com sucesso para o e-mail {}.", normalizedEmail);
    }
}
