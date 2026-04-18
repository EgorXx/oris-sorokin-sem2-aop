package ru.kpfu.itis.sorokin.statistic.dto;

public class MethodExecutionTimeDetailsDto {
    private final String methodName;
    private final long count;
    private final double minMs;
    private final double maxMs;
    private final double avgMs;
    private final double p50Ms;
    private final double p90Ms;
    private final double p95Ms;
    private final double p99Ms;

    public MethodExecutionTimeDetailsDto(
            String methodName,
            long count,
            double minMs,
            double maxMs,
            double avgMs,
            double p50Ms,
            double p90Ms,
            double p95Ms,
            double p99Ms
    ) {
        this.methodName = methodName;
        this.count = count;
        this.minMs = minMs;
        this.maxMs = maxMs;
        this.avgMs = avgMs;
        this.p50Ms = p50Ms;
        this.p90Ms = p90Ms;
        this.p95Ms = p95Ms;
        this.p99Ms = p99Ms;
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

    public double getP50Ms() {
        return p50Ms;
    }

    public double getP90Ms() {
        return p90Ms;
    }

    public double getP95Ms() {
        return p95Ms;
    }

    public double getP99Ms() {
        return p99Ms;
    }
}