package com.goodstrade.settlement.infrastructure.persistence;

import com.goodstrade.common.api.ApiResponse;
import com.goodstrade.settlement.infrastructure.client.MerchantClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MerchantIdProviderImplTest {

    @Mock
    private MerchantClient merchantClient;

    @InjectMocks
    private MerchantIdProviderImpl merchantIdProvider;

    @Test
    void findAllMerchantIdsEmptyWhenNullResponse() {
        when(merchantClient.listMerchantIds()).thenReturn(null);
        assertThat(merchantIdProvider.findAllMerchantIds()).isEmpty();
    }

    @Test
    void findAllMerchantIdsReturnsData() {
        when(merchantClient.listMerchantIds()).thenReturn(ApiResponse.success(List.of(1L, 2L)));
        assertThat(merchantIdProvider.findAllMerchantIds()).containsExactly(1L, 2L);
    }

    @Test
    void findAllMerchantIdsEmptyWhenNullData() {
        when(merchantClient.listMerchantIds()).thenReturn(ApiResponse.success(null));
        assertThat(merchantIdProvider.findAllMerchantIds()).isEmpty();
    }
}
