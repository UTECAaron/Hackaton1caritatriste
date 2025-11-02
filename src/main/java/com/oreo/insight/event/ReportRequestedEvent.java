package com.oreo.insight.event;

import lombok.Data;
import java.time.Instant;

@Data
public class ReportRequestedEvent {
    private String requestId;
    private Instant from;
    private Instant to;
    private String fromStr;
    private String toStr;
    private String branch;
    private String emailTo;
}
