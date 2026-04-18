package ru.kpfu.itis.sorokin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.kpfu.itis.sorokin.aop.annotation.CollectExecutionTimeMetric;
import ru.kpfu.itis.sorokin.aop.annotation.CollectMethodMetric;
import ru.kpfu.itis.sorokin.statistic.repository.ExecutionTimeStatisticRepository;

@Controller
public class ExecutionTimeStatisticController {

    private final ExecutionTimeStatisticRepository statisticRepository;

    public ExecutionTimeStatisticController(ExecutionTimeStatisticRepository statisticRepository) {
        this.statisticRepository = statisticRepository;
    }

    @CollectMethodMetric
    @CollectExecutionTimeMetric
    @GetMapping("/execution-time-statistics")
    public String getAllStatistics(Model model) {
        model.addAttribute("statistics", statisticRepository.getAllSummaries());
        return "execution-time-statistics";
    }

    @CollectMethodMetric
    @CollectExecutionTimeMetric
    @GetMapping("/execution-time-statistics/details")
    public String getMethodStatistics(@RequestParam("method") String methodName, Model model) {
        model.addAttribute("stat", statisticRepository.getDetails(methodName));
        return "execution-time-statistics-details";
    }
}
