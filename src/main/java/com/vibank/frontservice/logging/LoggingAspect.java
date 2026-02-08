package com.vibank.frontservice.logging;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class LoggingAspect {

    @Around("@annotation(com.vibank.frontservice.logging.LogExecutionTime)")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            Object result = pjp.proceed();
            long ms = System.currentTimeMillis() - start;
            log.info("Method {} executed in {} ms",
                    pjp.getSignature().toShortString(), ms);
            return result;
        } catch (Exception ex) {
            long ms = System.currentTimeMillis() - start;
            log.error("Method {} failed after {} ms",
                    pjp.getSignature().toShortString(), ms, ex);
            throw ex;
        }
    }
}