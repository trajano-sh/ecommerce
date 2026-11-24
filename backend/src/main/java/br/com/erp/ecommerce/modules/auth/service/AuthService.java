package br.com.erp.ecommerce.modules.auth.service;

import br.com.erp.ecommerce.core.exception.BusinessException;
import br.com.erp.ecommerce.core.exception.NotFoundException;
import br.com.erp.ecommerce.core.security.TokenService;
import br.com.erp.ecommerce.modules.auth.dto.AuthRequest;
import br.com.erp.ecommerce.modules.auth.dto.AuthResponse;
import br.com.erp.ecommerce.modules.auth.dto.UserRequest;
import br.com.erp.ecommerce.modules.auth.mapper.AuthMapper;
import br.com.erp.ecommerce.modules.user.domain.User;
import br.com.erp.ecommerce.modules.user.mapper.UserMapper;
import br.com.erp.ecommerce.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class AuthService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final AuthMapper authMapper;
    private final TokenService tokenService;

    @Transactional
    public AuthResponse login(AuthRequest request){
        if (!userRepository.existsByEmail(request.email())) {
            throw new NotFoundException("Email nao existe.");
        }
        var usernamePassword = new UsernamePasswordAuthenticationToken(request.email(), request.password());
        var auth = authenticationManager.authenticate(usernamePassword);
        var token = tokenService.generatetoken((User) auth.getPrincipal());
        return authMapper.fromEntity(token);
    }

    @Transactional
    public void register(UserRequest request){
        if (userRepository.existsByEmail(request.email())){
            throw new BusinessException("Esse email ja existe", HttpStatus.BAD_REQUEST);
        }
        String encryptedPassword = passwordEncoder.encode(request.password());
        User user = userMapper.toEntity(request, encryptedPassword);
        userRepository.save(user);
    }


}
