package com.ingker.blogvue.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceLoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(ServiceLoggingAspect.class);

    @Around("within(com.ingker.blogvue.service..*)")
    public Object logServiceCall(ProceedingJoinPoint joinPoint) throws Throwable {
        long startNanos = System.nanoTime();
        String method = joinPoint.getSignature().getDeclaringTypeName()
                + "." + joinPoint.getSignature().getName() + "()";
        try {
            logger.info("Invoke Service Method: {}", method);
            return joinPoint.proceed();
        } catch (Throwable exception) {
            logger.error("Service 方法执行失败: {}", method, exception);
            throw exception;
        }
    }
}
