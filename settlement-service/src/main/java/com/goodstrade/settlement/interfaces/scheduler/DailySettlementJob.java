package com.goodstrade.settlement.interfaces.scheduler;

import com.goodstrade.settlement.application.service.SettlementApplicationService;
import com.goodstrade.settlement.infrastructure.lock.SettlementLockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class DailySettlementJob {

    private final SettlementApplicationService settlementApplicationService;
    private final SettlementLockService lockService;

    @Scheduled(cron = "${app.settlement.cron:0 0 1 * * ?}")
    public void run() {
        LocalDate settlementDate = LocalDate.now(settlementApplicationService.getZoneId()).minusDays(1);
        lockService.executeWithLock("settlement:" + settlementDate, () -> {
            log.info("Starting daily settlement for {}", settlementDate);
            settlementApplicationService.settleAllMerchants(settlementDate);
            log.info("Completed daily settlement for {}", settlementDate);
        });
    }
}
