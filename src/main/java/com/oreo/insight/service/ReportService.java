package com.oreo.insight.service;

import com.oreo.insight.event.ReportRequestedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final SalesAggregationService aggregationService;
    private final MailService mailService;
    private final WebClient.Builder webClientBuilder;

    @Value("${GITHUB_MODELS_URL:https://api.github.com/models}")
    private String modelsUrl;

    @Value("${GITHUB_TOKEN:}")
    private String githubToken;

    @Value("${MODEL_ID:gpt-5-mini}")
    private String modelId;

    @Async("reportExecutor")
    @EventListener
    public void handleReport(ReportRequestedEvent event) {
        try {
            Instant from = event.getFrom()!=null? event.getFrom() : LocalDate.now().minusDays(7).atStartOfDay().toInstant(ZoneOffset.UTC);
            Instant to = event.getTo()!=null? event.getTo() : LocalDate.now().atStartOfDay().toInstant(ZoneOffset.UTC);

            SalesAggregationService.SalesAggregates agg = aggregationService.calculateAggregates(from, to, event.getBranch());

            String prompt = String.format("Eres un analista que escribe resúmenes breves y claros para emails corporativos. Con estos datos: totalUnits=%d, totalRevenue=%.2f, topSku=%s, topBranch=%s. Devuelve un resumen ≤120 palabras para enviar por email. En español.",
                    agg.getTotalUnits(), agg.getTotalRevenue(), agg.getTopSku(), agg.getTopBranch());

            String summary = callGithubModel(prompt);

            if (summary == null || summary.split("\\s+").length > 120) {
                summary = String.format("Resumen: vendimos %d unidades por un total de %.2f. SKU top: %s. Sucursal top: %s.",
                        agg.getTotalUnits(), agg.getTotalRevenue(), agg.getTopSku(), agg.getTopBranch());
        }

            String subject = String.format("Reporte Semanal Oreo - %s a %s", event.getFromStr(), event.getToStr());
            String body = summary + "\n\nPrincipales métricas:\n" +
                    String.format("TotalUnits: %d\nTotalRevenue: %.2f\nTopSku: %s\nTopBranch: %s",
                            agg.getTotalUnits(), agg.getTotalRevenue(), agg.getTopSku(), agg.getTopBranch());
            mailService.sendPlainText(event.getEmailTo(), subject, body);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private String callGithubModel(String prompt) {
        try {
            var client = webClientBuilder.baseUrl(modelsUrl).build();
            var payload = Map.of(
                    "model", modelId,
                    "messages", new Object[] {
                            Map.of("role","system","content","Eres un analista que escribe resúmenes breves y claros para emails corporativos."),
                            Map.of("role","user","content", prompt)
                    },
                    "max_tokens", 200
            );
            var resp = client.post()
                    .header("Authorization", "Bearer " + githubToken)
                    .bodyValue(payload)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            if (resp == null) return null;
            Object choices = resp.get("choices");
            if (choices instanceof java.util.List list && !list.isEmpty()) {
                Object first = list.get(0);
                if (first instanceof java.util.Map m) {
                    Object message = m.get("message");
                    if (message instanceof java.util.Map mm) {
                        return mm.getOrDefault("content", "").toString();
                    } else if (m.get("text") != null) {
                        return m.get("text").toString();
                    }
                }
            }
            if (resp.get("text") != null) return resp.get("text").toString();
            return null;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }
}
