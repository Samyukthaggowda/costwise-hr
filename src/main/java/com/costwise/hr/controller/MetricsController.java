package com.costwise.hr.controller;

import com.costwise.hr.dto.MetricsSummary;
import com.costwise.hr.service.BenchmarkService;
import com.costwise.hr.service.MetricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MetricsController {

    private final MetricsService metrics;
    private final BenchmarkService benchmark;

    @GetMapping("/metrics/summary")
    public MetricsSummary summary() { return metrics.summary(); }

    @DeleteMapping("/metrics")
    public void reset() { metrics.reset(); }

    /** Clears data, replays scripted conversations in both modes, returns the comparison. */
    @PostMapping("/benchmark")
    public MetricsSummary benchmark(@RequestParam(defaultValue = "3") int rounds) {
        return benchmark.run(Math.max(1, Math.min(rounds, 20)));
    }
}
