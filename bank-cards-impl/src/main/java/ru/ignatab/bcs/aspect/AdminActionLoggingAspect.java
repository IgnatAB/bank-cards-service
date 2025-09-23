package ru.ignatab.bcs.aspect;

import java.util.Arrays;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Аспект для логирования действий администратора.
 * <p>
 * Логирует вызовы всех методов AdminController перед их выполнением,
 * включая идентификатор администратора (Authentication.getName()) и аргументы метода.
 */
@Aspect
@Component
@Slf4j
public class AdminActionLoggingAspect {

    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *) && " +
              "within(ru.ignatab.bcs.controller.AdminController)")
    public void adminControllerMethods() {}

    @Before("adminControllerMethods() && execution(* *(..))")
    public void logBefore(JoinPoint joinPoint) {
        Authentication auth = Arrays.stream(joinPoint.getArgs())
            .filter(a -> a instanceof Authentication)
            .map(a -> (Authentication) a)
            .findFirst()
            .orElse(null);

        String username = auth != null ? auth.getName() : "unknown";

        log.info("Admin {} called method {} with arguments {}",
            username,
            joinPoint.getSignature().getName(),
            Arrays.toString(joinPoint.getArgs()));
    }
}
