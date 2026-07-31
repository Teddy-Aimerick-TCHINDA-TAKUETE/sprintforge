package com.sprintforge.backend.annotation;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * Intercepte chaque appel a une methode annotee {@link LogExecutionTime} et journalise
 * sa duree d'execution. Demonstration concrete de programmation orientee aspect :
 * la preoccupation transverse "mesurer le temps" reste totalement decouplee de la
 * logique metier des services qui portent l'annotation.
 */
@Aspect
@Component
@Slf4j
public class LogExecutionTimeAspect {

    @Around("@annotation(logExecutionTime)")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint, LogExecutionTime logExecutionTime) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            return joinPoint.proceed();
        } finally {
            long durationMs = System.currentTimeMillis() - start;
            String label = logExecutionTime.value().isBlank()
                    ? joinPoint.getSignature().toShortString()
                    : logExecutionTime.value();
            log.info("[Chrono] {} execute en {} ms", label, durationMs);
        }
    }
}
