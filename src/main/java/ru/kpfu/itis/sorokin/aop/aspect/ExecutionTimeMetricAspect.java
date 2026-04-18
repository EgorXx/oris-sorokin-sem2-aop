package ru.kpfu.itis.sorokin.aop.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import ru.kpfu.itis.sorokin.statistic.repository.ExecutionTimeStatisticRepository;

@Aspect
@Component
public class ExecutionTimeMetricAspect {

    private final ExecutionTimeStatisticRepository statisticRepository;

    public ExecutionTimeMetricAspect(ExecutionTimeStatisticRepository statisticRepository) {
        this.statisticRepository = statisticRepository;
    }

    @Around("@annotation(ru.kpfu.itis.sorokin.aop.annotation.CollectExecutionTimeMetric)")
    public Object collectExecutionTimeMetric(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();

        try {
            return joinPoint.proceed();
        } finally {
            long end = System.nanoTime();
            long executionTimeNs = end - start;

            statisticRepository.recordExecutionTime(buildMethodKey(joinPoint), executionTimeNs);
        }
    }

    private String buildMethodKey(ProceedingJoinPoint joinPoint) {
        return joinPoint.getSignature().getDeclaringTypeName()
                + "#"
                + joinPoint.getSignature().getName();
    }
}
