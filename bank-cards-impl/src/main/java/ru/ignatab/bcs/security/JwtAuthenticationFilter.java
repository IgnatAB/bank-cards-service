package ru.ignatab.bcs.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Фильтр аутентификации JWT для Spring Security.
 * <p>
 * Перехватывает каждый HTTP-запрос, извлекает JWT токен из заголовка "Authorization", проверяет его
 * валидность и устанавливает аутентификацию пользователя в {@link SecurityContextHolder}, если
 * токен корректен.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenUtil jwtTokenUtil;


    /**
     * Основной метод фильтрации HTTP-запроса.
     * <p>
     * Извлекает токен из заголовка "Authorization", проверяет его и, если валиден, создает объект
     * аутентификации с ролью пользователя и помещает его в SecurityContext.
     *
     * @param request     HTTP-запрос
     * @param response    HTTP-ответ
     * @param filterChain цепочка фильтров
     * @throws ServletException исключение сервлета
     * @throws IOException      ошибка ввода-вывода
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            if (jwtTokenUtil.validateToken(token)) {
                var userId = jwtTokenUtil.getUserIdFromToken(token);
                var role = jwtTokenUtil.getRoleFromToken(token);

                var auth = new UsernamePasswordAuthenticationToken(
                    userId.toString(),
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + role))
                );

                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }
        filterChain.doFilter(request, response);
    }
}
