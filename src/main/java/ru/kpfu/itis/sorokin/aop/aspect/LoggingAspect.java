package ru.kpfu.itis.sorokin.aop.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;


@Aspect
@Component
public class LoggingAspect {
    public static final Logger LOGGER = LoggerFactory.getLogger(LoggingAspect.class);

    @Pointcut("execution(* ru.kpfu.itis.sorokin..*.*(..))")
    public void logExecution() {

    }

    @Pointcut("@annotation(ru.kpfu.itis.sorokin.aop.annotation.Loggable)")
    public void logAnnotated() {
    }

    @Around("logAnnotated()")
    public Object log(ProceedingJoinPoint joinPoint) {
        LOGGER.debug("Entering log execution");

        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        String className = methodSignature.getDeclaringType().getSimpleName();
        String methodName = methodSignature.getName();
        LOGGER.info("Start execution: {}, {}", className, methodName);

        Object result;

        try {
            result = joinPoint.proceed();
        } catch (Throwable throwable) {
            throw new RuntimeException(throwable);
        }
        LOGGER.info("Finish execution: {}, {}", className, methodName);
        return result;
    }
}
