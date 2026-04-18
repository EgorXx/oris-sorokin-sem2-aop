package ru.kpfu.itis.sorokin.statistic.repository;


import ru.kpfu.itis.sorokin.statistic.dto.MethodExecutionTimeDetailsDto;
import ru.kpfu.itis.sorokin.statistic.dto.MethodExecutionTimeSummaryDto;

import java.util.List;

public interface ExecutionTimeStatisticRepository {
    void recordExecutionTime(String methodName, long executionTimeNs);

    List<MethodExecutionTimeSummaryDto> getAllSummaries();

    MethodExecutionTimeDetailsDto getDetails(String methodName);
}
