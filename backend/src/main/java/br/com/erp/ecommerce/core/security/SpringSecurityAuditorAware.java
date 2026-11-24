package br.com.erp.ecommerce.core.security;

import br.com.erp.ecommerce.modules.user.domain.User;
import br.com.erp.ecommerce.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SpringSecurityAuditorAware implements AuditorAware<User> {
    private final UserRepository userRepository;

    @Override
    public Optional<User> getCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof User user) {
            return Optional.of(user);
        }

        String login = null;
        if (principal instanceof UserDetails details) {
            login = details.getUsername();
        } else if (principal instanceof String str && !"anonymousUser".equals(str)) {
            login = str;
        }

        if (login == null || login.isBlank()) {
            return Optional.empty();
        }

        UserDetails found = userRepository.findByEmail(login);
        if (found instanceof User user) {
            return Optional.of(user);
        }

        return Optional.empty();
    }
}
