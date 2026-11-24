package br.com.erp.ecommerce.modules.user.service;

import br.com.erp.ecommerce.core.exception.BusinessException;
import br.com.erp.ecommerce.core.exception.NotFoundException;
import br.com.erp.ecommerce.core.util.PageResponse;
import br.com.erp.ecommerce.modules.user.domain.User;
import br.com.erp.ecommerce.modules.user.dto.UserResponse;
import br.com.erp.ecommerce.modules.user.dto.UserUpdateRequest;
import br.com.erp.ecommerce.modules.user.mapper.UserMapper;
import br.com.erp.ecommerce.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public PageResponse<UserResponse> listAll(Pageable pageable) {
        return PageResponse.from(userRepository.findAll(pageable).map(userMapper::fromEntity));
    }

    public UserResponse me(User user) {
        return userMapper.fromEntity(user);
    }

    public UserResponse findById(Long userId) {
        return userMapper.fromEntity(findByUserId(userId));
    }

    @Transactional
    public UserResponse update(User user, UserUpdateRequest request) {
        if (request.email() != null && userRepository.existsByEmail(request.email()))
            throw new BusinessException("Esse email ja existe", HttpStatus.CONFLICT);

        User update = userMapper.updateEntity(user, request);
        User saved = userRepository.save(update);
        return userMapper.fromEntity(saved);
    }

    private User findByUserId(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new NotFoundException("Usuario nao encotrado."));
    }
}
