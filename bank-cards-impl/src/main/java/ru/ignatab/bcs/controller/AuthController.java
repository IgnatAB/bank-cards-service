package ru.ignatab.bcs.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.ignatab.bcs.dto.LoginRequest;
import ru.ignatab.bcs.model.entity.User;
import ru.ignatab.bcs.security.JwtTokenUtil;
import ru.ignatab.bcs.service.impl.UserServiceImpl;
import ru.ignatab.bcs.util.ConstantsUtil;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth API", description = "Аутентификация и получение JWT токена")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final UserServiceImpl userService;

    @PostMapping("/login")
    @Operation(
        summary = "Аутентификация пользователя",
        description = "Принимает email и пароль, возвращает JWT токен"
    )
    public String login(@RequestBody LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userService.getUserByEmail(request.email())
            .orElseThrow(() -> new IllegalArgumentException(ConstantsUtil.USER_NOT_FOUND));

        return jwtTokenUtil.generateToken(user.getUserId(), user.getRole().name());
    }
}