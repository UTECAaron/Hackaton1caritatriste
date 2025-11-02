package com.oreo.insight.service;

import com.oreo.insight.entity.Sale;
import com.oreo.insight.repo.SalesRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SalesAggregationService {

    private final SalesRepository salesRepository;

    @Data
    @AllArgsConstructor
    public static class SalesAggregates {
        private long totalUnits;
        private double totalRevenue;
        private String topSku;
        private String topBranch;
    }

    public SalesAggregates calculateAggregates(Instant from, Instant to, String branch) {
        List<Sale> sales = salesRepository.findByDateRangeAndBranch(from, to, branch);
        if (sales == null || sales.isEmpty()) return new SalesAggregates(0,0.0,null,null);

        long totalUnits = sales.stream().mapToLong(Sale::getUnits).sum();
        double totalRevenue = sales.stream().mapToDouble(s -> s.getUnits() * s.getPrice()).sum();

        Map<String, Long> skuToUnits = new HashMap<>();
        Map<String, Long> branchToUnits = new HashMap<>();

        for (Sale s : sales) {
            skuToUnits.put(s.getSku(), skuToUnits.getOrDefault(s.getSku(), 0L) + s.getUnits());
            branchToUnits.put(s.getBranch(), branchToUnits.getOrDefault(s.getBranch(), 0L) + s.getUnits());
        }

        String topSku = skuToUnits.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).orElse(null);

        String topBranch = branchToUnits.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).orElse(null);

        return new SalesAggregates(totalUnits, Math.round(totalRevenue * 100.0) / 100.0, topSku, topBranch);
    }
}
