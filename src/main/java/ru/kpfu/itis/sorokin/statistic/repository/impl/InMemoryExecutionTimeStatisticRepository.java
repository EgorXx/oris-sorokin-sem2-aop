package ru.kpfu.itis.sorokin.statistic.repository.impl;

import org.springframework.stereotype.Component;
import ru.kpfu.itis.sorokin.statistic.repository.ExecutionTimeStatisticRepository;
import ru.kpfu.itis.sorokin.statistic.entity.MethodExecutionTimeStatistic;
import ru.kpfu.itis.sorokin.statistic.dto.MethodExecutionTimeDetailsDto;
import ru.kpfu.itis.sorokin.statistic.dto.MethodExecutionTimeSummaryDto;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryExecutionTimeStatisticRepository implements ExecutionTimeStatisticRepository {

    private final ConcurrentHashMap<String, MethodExecutionTimeStatistic> statistics = new ConcurrentHashMap<>();

    @Override
    public void recordExecutionTime(String methodName, long executionTimeNs) {
        statistics.computeIfAbsent(methodName, key -> new MethodExecutionTimeStatistic())
                .addExecutionTime(executionTimeNs);
    }

    @Override
    public List<MethodExecutionTimeSummaryDto> getAllSummaries() {
        return statistics.entrySet()
                .stream()
                .map(entry -> {
                    String methodName = entry.getKey();
                    MethodExecutionTimeStatistic stat = entry.getValue();

                    return new MethodExecutionTimeSummaryDto(
                            methodName,
                            stat.getCount(),
                            nsToMs(stat.getMinNs()),
                            nsToMs(stat.getMaxNs()),
                            nsToMs(stat.getAverageNs())
                    );
                })
                .sorted(Comparator.comparing(MethodExecutionTimeSummaryDto::getMethodName))
                .toList();
    }

    @Override
    public MethodExecutionTimeDetailsDto getDetails(String methodName) {
        MethodExecutionTimeStatistic stat = statistics.get(methodName);

        if (stat == null) {
            return new MethodExecutionTimeDetailsDto(
                    methodName,
                    0L,
                    0.0,
                    0.0,
                    0.0,
                    0.0,
                    0.0,
                    0.0,
                    0.0
            );
        }

        return new MethodExecutionTimeDetailsDto(
                methodName,
                stat.getCount(),
                nsToMs(stat.getMinNs()),
                nsToMs(stat.getMaxNs()),
                nsToMs(stat.getAverageNs()),
                nsToMs(stat.getPercentileNs(50)),
                nsToMs(stat.getPercentileNs(90)),
                nsToMs(stat.getPercentileNs(95)),
                nsToMs(stat.getPercentileNs(99))
        );
    }

    private double nsToMs(double ns) {
        return ns / 1_000_000.0;
    }

    private double nsToMs(long ns) {
        return ns / 1_000_000.0;
    }
}