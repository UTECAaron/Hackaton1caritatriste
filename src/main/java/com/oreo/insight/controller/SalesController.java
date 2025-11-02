package com.oreo.insight.controller;

import com.oreo.insight.dto.SalesDTOs;
import com.oreo.insight.entity.Sale;
import com.oreo.insight.event.ReportRequestedEvent;
import com.oreo.insight.service.SalesAggregationService;
import com.oreo.insight.service.SalesService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/sales")
@RequiredArgsConstructor
public class SalesController {

    private final SalesService salesService;
    private final SalesAggregationService aggregationService;
    private final ApplicationEventPublisher eventPublisher;

    @PostMapping
    public ResponseEntity<?> createSale(@RequestBody SalesDTOs.CreateSaleRequest req, Authentication auth) {
        try {
            String username = auth.getName();
            boolean isBranch = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_BRANCH"));
            String branch = null;
            if (isBranch) {
                branch = req.getBranch();
            }
            Sale s = salesService.createSale(req, username, isBranch, branch);
            return ResponseEntity.status(201).body(s);
        } catch (SecurityException se) {
            return ResponseEntity.status(403).body(Map.of("error","FORBIDDEN","message", se.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(400).body(Map.of("error","BAD_REQUEST","message", ex.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSale(@PathVariable Long id, Authentication auth) {
        var opt = salesService.findById(id);
        if (opt.isEmpty()) return ResponseEntity.status(404).body(Map.of("error","NOT_FOUND","message","Sale not found"));
        var s = opt.get();
        return ResponseEntity.ok(s);
    }

    @GetMapping
    public ResponseEntity<?> list(@RequestParam(required = false) String from,
                                  @RequestParam(required = false) String to,
                                  @RequestParam(required = false) String branch) {
        Instant fromI = from!=null? LocalDate.parse(from).atStartOfDay().toInstant(ZoneOffset.UTC) : Instant.now().minusSeconds(7*24*3600);
        Instant toI = to!=null? LocalDate.parse(to).plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC) : Instant.now();
        List<Sale> list = salesService.list(fromI,toI,branch);
        return ResponseEntity.ok(list);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody SalesDTOs.CreateSaleRequest req, Authentication auth) {
        try {
            boolean isBranch = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_BRANCH"));
            String branch = null;
            Sale s = salesService.update(id, req, isBranch, branch);
            return ResponseEntity.ok(s);
        } catch (SecurityException se) {
            return ResponseEntity.status(403).body(Map.of("error","FORBIDDEN","message", se.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(400).body(Map.of("error","BAD_REQUEST","message", ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, Authentication auth) {
        boolean isCentral = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CENTRAL"));
        if (!isCentral) return ResponseEntity.status(403).body(Map.of("error","FORBIDDEN","message","Only central can delete"));
        salesService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/summary/weekly")
    public ResponseEntity<?> requestWeekly(@RequestBody SalesDTOs.SummaryRequest req, Authentication auth) {
        boolean isBranch = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_BRANCH"));
        String branchOfUser = null;
        if (isBranch && req.getBranch()!=null && !req.getBranch().equals(branchOfUser)) {
            return ResponseEntity.status(403).body(Map.of("error","FORBIDDEN","message","Branch users can only request for their branch"));
        }
        if (req.getEmailTo() == null || req.getEmailTo().isBlank()) {
            return ResponseEntity.status(400).body(Map.of("error","BAD_REQUEST","message","emailTo is required"));
        }
        ReportRequestedEvent ev = new ReportRequestedEvent();
        ev.setRequestId(UUID.randomUUID().toString());
        if (req.getFrom()!=null) ev.setFrom(LocalDate.parse(req.getFrom()).atStartOfDay().toInstant(ZoneOffset.UTC));
        if (req.getTo()!=null) ev.setTo(LocalDate.parse(req.getTo()).atStartOfDay().toInstant(ZoneOffset.UTC));
        ev.setFromStr(req.getFrom()!=null?req.getFrom():LocalDate.now().minusDays(7).toString());
        ev.setToStr(req.getTo()!=null?req.getTo():LocalDate.now().toString());
        ev.setBranch(req.getBranch());
        ev.setEmailTo(req.getEmailTo());
        eventPublisher.publishEvent(ev);
        return ResponseEntity.accepted().body(Map.of(
                "requestId", ev.getRequestId(),
                "status","PROCESSING",
                "message","Su solicitud de reporte está siendo procesada. Recibirá el resumen en unos momentos.",
                "estimatedTime","30-60 segundos",
                "requestedAt",Instant.now().toString()
        ));
    }
}
