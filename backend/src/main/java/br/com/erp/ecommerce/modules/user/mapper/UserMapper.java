package br.com.erp.ecommerce.modules.user.mapper;

import br.com.erp.ecommerce.modules.auth.dto.UserRequest;
import br.com.erp.ecommerce.modules.user.domain.User;
import br.com.erp.ecommerce.modules.user.domain.enums.UserRole;
import br.com.erp.ecommerce.modules.user.dto.UserResponse;
import br.com.erp.ecommerce.modules.user.dto.UserUpdateRequest;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public User toEntity(UserRequest request, String encryptedPassword) {
        User user = new User();
        user.setNome(request.nome());
        user.setEmail(request.email());
        user.setPassword(encryptedPassword);
        user.setUserRole(UserRole.ADMIN);
        return user;
    }

    public UserResponse fromEntity(User user) {
        return new UserResponse(user.getId(),
                user.getNome(),
                user.getEmail(),
                user.getUserRole(),
                user.getCriadoEm(),
                user.getAtualizadoEm());
    }

    public User updateEntity(User user, UserUpdateRequest request) {
        if (request.nome() != null) user.setNome(request.nome());
        if (request.email() != null) user.setEmail(request.email());
        return user;
    }
}
