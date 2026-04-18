package ru.kpfu.itis.sorokin.statistic.repository;

import ru.kpfu.itis.sorokin.statistic.entity.MethodStatistic;

import java.util.Map;

public interface StatisticRepository {
    void incrementTotalCall();

    void incrementSuccessCallByMethod(String method);

    void incrementFailedCallByMethod(String method);

    MethodStatistic getStatisticByMethod(String method);

    Integer getTotalCall();

    Map<String, MethodStatistic> getAll();
}
