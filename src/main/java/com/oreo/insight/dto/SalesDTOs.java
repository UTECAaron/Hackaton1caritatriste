package com.oreo.insight.dto;

import lombok.Data;
import java.time.Instant;

public class SalesDTOs {
    @Data
    public static class CreateSaleRequest {
        private String sku;
        private Integer units;
        private Double price;
        private String branch;
        private Instant soldAt;
    }

    @Data
    public static class SaleResponse {
        private Long id;
        private String sku;
        private Integer units;
        private Double price;
        private String branch;
        private Instant soldAt;
        private String createdBy;
    }

    @Data
    public static class SummaryRequest {
        private String from; // yyyy-MM-dd
        private String to;   // yyyy-MM-dd
        private String branch;
        private String emailTo;
    }
}
