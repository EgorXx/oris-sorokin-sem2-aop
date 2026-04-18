package ru.kpfu.itis.sorokin.statistic.entity;

import java.util.concurrent.atomic.AtomicInteger;

public class MethodStatistic {
    private final AtomicInteger totalCount;
    private final AtomicInteger successCount;
    private final AtomicInteger failedCount;

    public MethodStatistic() {
        this.totalCount = new AtomicInteger();
        this.successCount = new AtomicInteger();
        this.failedCount = new AtomicInteger();
    }

    public void incrementSuccess() {
        totalCount.incrementAndGet();
        successCount.incrementAndGet();
    }

    public void incrementFailed() {
        totalCount.incrementAndGet();
        failedCount.incrementAndGet();
    }

    public Integer getTotalCount() {
        return totalCount.get();
    }

    public Integer getSuccessCount() {
        return successCount.get();
    }

    public Integer getFailedCount() {
        return failedCount.get();
    }
}
