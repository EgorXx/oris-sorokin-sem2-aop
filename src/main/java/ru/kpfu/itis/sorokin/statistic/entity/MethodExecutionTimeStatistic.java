package ru.kpfu.itis.sorokin.statistic.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MethodExecutionTimeStatistic {
    private final List<Long> executionTimesNs = new ArrayList<>();

    public synchronized void addExecutionTime(long executionTimeNs) {
        executionTimesNs.add(executionTimeNs);
    }

    public synchronized long getCount() {
        return executionTimesNs.size();
    }

    public synchronized long getMinNs() {
        if (executionTimesNs.isEmpty()) {
            return 0L;
        }

        long min = Long.MAX_VALUE;
        for (Long value : executionTimesNs) {
            if (value < min) {
                min = value;
            }
        }
        return min;
    }

    public synchronized long getMaxNs() {
        if (executionTimesNs.isEmpty()) {
            return 0L;
        }

        long max = Long.MIN_VALUE;
        for (Long value : executionTimesNs) {
            if (value > max) {
                max = value;
            }
        }
        return max;
    }

    public synchronized double getAverageNs() {
        if (executionTimesNs.isEmpty()) {
            return 0.0;
        }

        long sum = 0L;
        for (Long value : executionTimesNs) {
            sum += value;
        }
        return (double) sum / executionTimesNs.size();
    }

    public synchronized double getPercentileNs(double percentile) {
        if (executionTimesNs.isEmpty()) {
            return 0.0;
        }

        if (percentile < 0 || percentile > 100) {
            throw new IllegalArgumentException("Percentile must be between 0 and 100");
        }

        List<Long> sorted = new ArrayList<>(executionTimesNs);
        Collections.sort(sorted);

        if (sorted.size() == 1) {
            return sorted.get(0);
        }

        double rank = percentile / 100.0 * (sorted.size() - 1);
        int lowerIndex = (int) Math.floor(rank);
        int upperIndex = (int) Math.ceil(rank);

        if (lowerIndex == upperIndex) {
            return sorted.get(lowerIndex);
        }

        double lowerValue = sorted.get(lowerIndex);
        double upperValue = sorted.get(upperIndex);
        double fraction = rank - lowerIndex;

        return lowerValue + (upperValue - lowerValue) * fraction;
    }

    public synchronized List<Long> getAllExecutionTimesNs() {
        return List.copyOf(executionTimesNs);
    }
}