package br.com.erp.ecommerce.modules.user.controller;

import br.com.erp.ecommerce.core.util.PageResponse;
import br.com.erp.ecommerce.modules.user.domain.User;
import br.com.erp.ecommerce.modules.user.dto.UserResponse;
import br.com.erp.ecommerce.modules.user.dto.UserUpdateRequest;
import br.com.erp.ecommerce.modules.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/usuarios")
public class UserController {
    private final UserService userService;

    @PutMapping("/eu")
    public ResponseEntity<UserResponse> update(@AuthenticationPrincipal User user, @RequestBody @Valid UserUpdateRequest request) {
        return ResponseEntity.ok(userService.update(user, request));
    }

    @GetMapping("/eu")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(userService.me(user));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> me(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.findById(userId));
    }

    @GetMapping
    public ResponseEntity<PageResponse<UserResponse>> listAll(@PageableDefault Pageable pageable) {
        return ResponseEntity.ok(userService.listAll(pageable));
    }
}
