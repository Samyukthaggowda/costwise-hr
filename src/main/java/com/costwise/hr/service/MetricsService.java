package com.costwise.hr.service;

import com.costwise.hr.dto.MetricsSummary;
import com.costwise.hr.dto.MetricsSummary.ModeStats;
import com.costwise.hr.entity.QueryMetric;
import com.costwise.hr.repo.CacheEntryRepository;
import com.costwise.hr.repo.ChatMessageRepository;
import com.costwise.hr.repo.QueryMetricRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MetricsService {

    private final QueryMetricRepository metricRepo;
    private final CacheEntryRepository cacheRepo;
    private final ChatMessageRepository messageRepo;

    public MetricsSummary summary() {
        List<QueryMetric> all = metricRepo.findAll();
        ModeStats base = stats("baseline", all);
        ModeStats opt = stats("optimized", all);
        Double reduction = (base.queries() > 0 && opt.queries() > 0 && base.avgCostPerConversation() > 0)
                ? round((base.avgCostPerConversation() - opt.avgCostPerConversation()) / base.avgCostPerConversation() * 100, 2)
                : null; // Cost Reduction % = (Baseline - Optimized) / Baseline x 100
        return new MetricsSummary(base, opt, reduction);
    }

    private ModeStats stats(String mode, List<QueryMetric> all) {
        List<QueryMetric> rows = all.stream().filter(m -> mode.equals(m.getMode())).toList();
        if (rows.isEmpty()) return new ModeStats(mode, 0, 0, 0, 0, 0, 0, 0);
        long convs = rows.stream().map(QueryMetric::getConversationId).distinct().count();
        double total = rows.stream().mapToDouble(QueryMetric::getTotalCost).sum();
        return new ModeStats(mode, rows.size(), convs,
                round(total / rows.size(), 8), round(total / convs, 8),
                round(rows.stream().filter(QueryMetric::isCacheHit).count() * 100.0 / rows.size(), 2),
                round(rows.stream().mapToLong(QueryMetric::getLatencyMs).average().orElse(0), 2),
                round(rows.stream().mapToInt(QueryMetric::getInputTokens).average().orElse(0), 1));
    }

    public void reset() {
        metricRepo.deleteAll();
        cacheRepo.deleteAll();
        messageRepo.deleteAll();
    }

    private static double round(double v, int places) {
        double f = Math.pow(10, places);
        return Math.round(v * f) / f;
    }
}
