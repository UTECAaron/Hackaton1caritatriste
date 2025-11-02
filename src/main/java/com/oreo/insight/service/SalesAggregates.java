package com.oreo.insight.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalesAggregates {
    private int totalUnits;
    private double totalRevenue;
    private String topSku;
    private String topBranch;
}
