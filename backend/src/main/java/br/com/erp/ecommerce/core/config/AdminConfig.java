package br.com.erp.ecommerce.core.config;

import br.com.erp.ecommerce.modules.user.domain.User;
import br.com.erp.ecommerce.modules.user.domain.enums.UserRole;
import br.com.erp.ecommerce.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class AdminConfig implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.name:Administrador}")
    private String name;

    @Value("${admin.email:}")
    private String email;

    @Value("${admin.password:}")
    private String password;

    @Value("${admin.socio.name:Administrador Sócio}")
    private String nameSocio;

    @Value("${admin.socio.email:}")
    private String emailSocio;

    @Value("${admin.socio.password:}")
    private String passwordSocio;

    @Override
    public void run(String... args) {
        createAdminIfNotExists(name, email, password, "admin");
        createAdminIfNotExists(nameSocio, emailSocio, passwordSocio, "admin.socio");
    }

    private void createAdminIfNotExists(String rawName, String rawEmail, String rawPassword, String configPrefix) {
        if (!StringUtils.hasText(rawEmail) || !StringUtils.hasText(rawPassword)) {
            log.warn("Configuração de admin ignorada: {}.email ou {}.password não definidos.", configPrefix, configPrefix);
            return;
        }

        String normalizedEmail = rawEmail.trim().toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            log.debug("Usuário admin já existe para o e-mail {}.", normalizedEmail);
            return;
        }

        User admin = new User();
        admin.setNome(StringUtils.hasText(rawName) ? rawName.trim() : "Administrador");
        admin.setEmail(normalizedEmail);
        admin.setPassword(passwordEncoder.encode(rawPassword));
        admin.setUserRole(UserRole.ADMIN);

        userRepository.save(admin);
        log.info("Usuário admin criado com sucesso para o e-mail {}.", normalizedEmail);
    }
}