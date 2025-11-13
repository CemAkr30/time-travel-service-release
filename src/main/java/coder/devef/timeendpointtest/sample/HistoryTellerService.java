package coder.devef.timeendpointtest.sample;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class HistoryTellerService {

  private final ReportService reportService;

  @Scheduled(fixedRate = 1000L)
  public void tellIt(){
    final LocalDateTime localDateTime = reportService.generateReportLocalDateTime();

    log.info("Virtual Local Date Time: {}", localDateTime);
  }
}
