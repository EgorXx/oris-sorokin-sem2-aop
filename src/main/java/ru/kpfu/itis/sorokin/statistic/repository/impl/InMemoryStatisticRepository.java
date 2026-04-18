package ru.kpfu.itis.sorokin.statistic.repository.impl;

import org.springframework.stereotype.Component;
import ru.kpfu.itis.sorokin.statistic.entity.MethodStatistic;
import ru.kpfu.itis.sorokin.statistic.repository.StatisticRepository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class InMemoryStatisticRepository implements StatisticRepository  {
    private final AtomicInteger totalCount;
    private final ConcurrentHashMap<String, MethodStatistic> statisticByMethod;

    public InMemoryStatisticRepository() {
        totalCount = new AtomicInteger();
        statisticByMethod = new ConcurrentHashMap<>();
    }

    @Override
    public void incrementTotalCall() {
        totalCount.incrementAndGet();
    }

    @Override
    public void incrementSuccessCallByMethod(String method) {
        statisticByMethod.computeIfAbsent(method, key -> new MethodStatistic())
                .incrementSuccess();
    }

    @Override
    public void incrementFailedCallByMethod(String method) {
        statisticByMethod.computeIfAbsent(method, key -> new MethodStatistic())
                .incrementFailed();
    }

    @Override
    public MethodStatistic getStatisticByMethod(String method) {
        return statisticByMethod.get(method);
    }

    @Override
    public Integer getTotalCall() {
        return totalCount.get();
    }

    @Override
    public Map<String, MethodStatistic> getAll() {
        return Map.copyOf(statisticByMethod);
    }

}
