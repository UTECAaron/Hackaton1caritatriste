package com.oreo.insight.service;

import com.oreo.insight.entity.Sale;
import com.oreo.insight.repo.SalesRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SalesAggregationServiceTest {

    @Mock
    private SalesRepository salesRepository;

    @InjectMocks
    private SalesAggregationService salesAggregationService;

    // Helper para crear objetos Sale
    private Sale createSale(String sku, int units, double price, String branch) {
        return Sale.builder()
                .sku(sku)
                .units(units)
                .price(price)
                .branch(branch)
                .soldAt(Instant.now())
                .createdBy("testUser")
                .build();
    }

    @Test
    void testCalculateAggregatesWithValidData() {
        List<Sale> mockSales = List.of(
                createSale("OREO_CLASSIC", 10, 1.99, "Miraflores"),
                createSale("OREO_DOUBLE", 5, 2.49, "San Isidro"),
                createSale("OREO_CLASSIC", 15, 1.99, "Miraflores")
        );

        // Matcher genérico para cualquier Instant y cualquier branch (incluso null)
        when(salesRepository.findByDateRangeAndBranch(any(), any(), any())).thenReturn(mockSales);

        SalesAggregationService.SalesAggregates result = salesAggregationService.calculateAggregates(
                Instant.now().minusSeconds(7 * 24 * 3600),
                Instant.now(),
                null
        );

        assertThat(result.getTotalUnits()).isEqualTo(30);
        assertThat(result.getTotalRevenue()).isEqualTo(62.2);
        assertThat(result.getTopSku()).isEqualTo("OREO_CLASSIC");
        assertThat(result.getTopBranch()).isEqualTo("Miraflores");
    }

    @Test
    void testCalculateAggregatesWithEmptyList() {
        when(salesRepository.findByDateRangeAndBranch(any(), any(), any())).thenReturn(List.of());

        SalesAggregationService.SalesAggregates result = salesAggregationService.calculateAggregates(
                Instant.now().minusSeconds(7 * 24 * 3600),
                Instant.now(),
                null
        );

        assertThat(result.getTotalUnits()).isEqualTo(0);
        assertThat(result.getTotalRevenue()).isEqualTo(0.0);
        assertThat(result.getTopSku()).isNull();
        assertThat(result.getTopBranch()).isNull();
    }

    @Test
    void testCalculateAggregatesFilteredByBranch() {
        List<Sale> mockSales = List.of(
                createSale("OREO_CLASSIC", 10, 1.99, "Miraflores"),
                createSale("OREO_DOUBLE", 5, 2.49, "San Isidro")
        );

        when(salesRepository.findByDateRangeAndBranch(any(), any(), any())).thenReturn(List.of(mockSales.get(0)));

        SalesAggregationService.SalesAggregates result = salesAggregationService.calculateAggregates(
                Instant.now().minusSeconds(7 * 24 * 3600),
                Instant.now(),
                "Miraflores"
        );

        assertThat(result.getTotalUnits()).isEqualTo(10);
        assertThat(result.getTotalRevenue()).isEqualTo(19.9);
        assertThat(result.getTopSku()).isEqualTo("OREO_CLASSIC");
        assertThat(result.getTopBranch()).isEqualTo("Miraflores");
    }

    @Test
    void testCalculateAggregatesFilteredByDates() {
        List<Sale> mockSales = List.of(
                createSale("OREO_CLASSIC", 20, 1.5, "Miraflores")
        );

        when(salesRepository.findByDateRangeAndBranch(any(), any(), any())).thenReturn(mockSales);

        SalesAggregationService.SalesAggregates result = salesAggregationService.calculateAggregates(
                Instant.now().minusSeconds(14 * 24 * 3600),
                Instant.now().minusSeconds(7 * 24 * 3600),
                null
        );

        assertThat(result.getTotalUnits()).isEqualTo(20);
        assertThat(result.getTotalRevenue()).isEqualTo(30.0);
        assertThat(result.getTopSku()).isEqualTo("OREO_CLASSIC");
        assertThat(result.getTopBranch()).isEqualTo("Miraflores");
    }

    @Test
    void testCalculateAggregatesTopSkuWithTie() {
        List<Sale> mockSales = List.of(
                createSale("OREO_CLASSIC", 10, 2.0, "Miraflores"),
                createSale("OREO_DOUBLE", 10, 1.5, "San Isidro")
        );

        when(salesRepository.findByDateRangeAndBranch(any(), any(), any())).thenReturn(mockSales);

        SalesAggregationService.SalesAggregates result = salesAggregationService.calculateAggregates(
                Instant.now().minusSeconds(7 * 24 * 3600),
                Instant.now(),
                null
        );

        assertThat(result.getTotalUnits()).isEqualTo(20);
        assertThat(result.getTotalRevenue()).isEqualTo(35.0);
        assertThat(List.of("OREO_CLASSIC", "OREO_DOUBLE")).contains(result.getTopSku());
    }
}
