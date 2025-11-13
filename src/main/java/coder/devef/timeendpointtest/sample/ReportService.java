package coder.devef.timeendpointtest.sample;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private final Clock clock;

    public ReportService(Clock clock) {
        this.clock = clock;
    }

    public OffsetDateTime generateReportTimestamp() {
        return OffsetDateTime.now(clock);
    }

    public LocalDateTime generateReportLocalDateTime(){
        return LocalDateTime.now(clock);
    }
}

