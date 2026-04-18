package ru.kpfu.itis.sorokin.aop.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import ru.kpfu.itis.sorokin.statistic.repository.StatisticRepository;

@Aspect
@Component
public class MethodMetricAspect {

    private final StatisticRepository statisticRepository;

    public MethodMetricAspect(StatisticRepository statisticRepository) {
        this.statisticRepository = statisticRepository;
    }

    @Around("@annotation(ru.kpfu.itis.sorokin.aop.annotation.CollectMethodMetric)")
    public Object collectMetric(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodKey = buildMethodKey(joinPoint);

        statisticRepository.incrementTotalCall();

        try {
            Object result = joinPoint.proceed();
            statisticRepository.incrementSuccessCallByMethod(methodKey);
            return result;
        } catch (Throwable ex) {
            statisticRepository.incrementFailedCallByMethod(methodKey);
            throw ex;
        }
    }

    private String buildMethodKey(ProceedingJoinPoint joinPoint) {
        return joinPoint.getSignature().getDeclaringTypeName()
                + "#"
                + joinPoint.getSignature().getName();
    }
}
