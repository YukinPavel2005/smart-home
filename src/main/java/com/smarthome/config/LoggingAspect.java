package com.smarthome.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;

// логируем каждый вызов контроллеров и сервисов: что вызвали, с чем и сколько заняло
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    @Around("within(com.smarthome.controller..*)")
    public Object logController(ProceedingJoinPoint joinPoint) throws Throwable {
        return logCall(joinPoint, "API");
    }

    @Around("within(com.smarthome.service..*) && !within(com.smarthome.service.NotificationService)")
    public Object logService(ProceedingJoinPoint joinPoint) throws Throwable {
        return logCall(joinPoint, "SERVICE");
    }

    private Object logCall(ProceedingJoinPoint joinPoint, String layer) throws Throwable {
        String method = joinPoint.getSignature().getDeclaringType().getSimpleName() + "." + joinPoint.getSignature().getName();
        if (log.isDebugEnabled()) {
            log.debug("[{}] -> {}({})", layer, method, args(joinPoint.getArgs()));
        }
        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            log.debug("[{}] <- {} done in {} ms", layer, method, System.currentTimeMillis() - start);
            return result;
        } catch (Exception e) {
            log.warn("[{}] !! {} failed in {} ms: {}", layer, method, System.currentTimeMillis() - start, e.getMessage());
            throw e;
        }
    }

    // пароли и файлы в лог не пишем
    private String args(Object[] args) {
        return String.join(", ", Arrays.stream(args).map(arg -> {
            if (arg == null) {
                return "null";
            }
            if (arg instanceof MultipartFile file) {
                return "file:" + file.getOriginalFilename();
            }
            String text = arg.toString();
            if (text.contains("password")) {
                return arg.getClass().getSimpleName() + "[скрыто]";
            }
            return text.length() > 200 ? text.substring(0, 200) + "..." : text;
        }).toList());
    }
}
