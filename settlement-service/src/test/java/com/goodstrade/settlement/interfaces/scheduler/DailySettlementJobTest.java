package com.goodstrade.settlement.interfaces.scheduler;

import com.goodstrade.settlement.application.service.SettlementApplicationService;
import com.goodstrade.settlement.infrastructure.lock.SettlementLockService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.ZoneId;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DailySettlementJobTest {

    @Mock
    private SettlementApplicationService settlementApplicationService;
    @Mock
    private SettlementLockService lockService;

    @InjectMocks
    private DailySettlementJob dailySettlementJob;

    @Test
    void runInvokesSettlementUnderLock() {
        when(settlementApplicationService.getZoneId()).thenReturn(ZoneId.of("Asia/Shanghai"));
        doAnswer(inv -> {
            Runnable action = inv.getArgument(1);
            action.run();
            return null;
        }).when(lockService).executeWithLock(anyString(), any(Runnable.class));

        dailySettlementJob.run();

        verify(settlementApplicationService).settleAllMerchants(any());
    }
}
