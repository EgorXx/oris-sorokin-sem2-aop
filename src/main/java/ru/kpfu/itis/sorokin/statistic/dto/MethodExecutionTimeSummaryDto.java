package ru.kpfu.itis.sorokin.statistic.dto;

public class MethodExecutionTimeSummaryDto {
    private final String methodName;
    private final long count;
    private final double minMs;
    private final double maxMs;
    private final double avgMs;

    public MethodExecutionTimeSummaryDto(String methodName, long count, double minMs, double maxMs, double avgMs) {
        this.methodName = methodName;
        this.count = count;
        this.minMs = minMs;
        this.maxMs = maxMs;
        this.avgMs = avgMs;
    }

    public String getMethodName() {
        return methodName;
    }

    public long getCount() {
        return count;
    }

    public double getMinMs() {
        return minMs;
    }

    public double getMaxMs() {
        return maxMs;
    }

    public double getAvgMs() {
        return avgMs;
    }
}