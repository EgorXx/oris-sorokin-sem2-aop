package ru.kpfu.itis.sorokin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ru.kpfu.itis.sorokin.aop.annotation.CollectExecutionTimeMetric;
import ru.kpfu.itis.sorokin.aop.annotation.CollectMethodMetric;
import ru.kpfu.itis.sorokin.statistic.repository.StatisticRepository;

@Controller
public class MethodMetricController {
    private final StatisticRepository statisticRepository;

    public MethodMetricController(StatisticRepository statisticRepository) {
        this.statisticRepository = statisticRepository;
    }

    @CollectMethodMetric
    @CollectExecutionTimeMetric
    @GetMapping("/metric/method")
    public String getMethodMetric(Model model) {
        model.addAttribute("totalCount", statisticRepository.getTotalCall());
        model.addAttribute("statistics", statisticRepository.getAll());
        return "metric_methods";
    }

}
