package com.goodstrade.settlement.infrastructure.persistence;

import com.goodstrade.settlement.domain.repository.MerchantIdProvider;
import com.goodstrade.settlement.infrastructure.client.MerchantClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class MerchantIdProviderImpl implements MerchantIdProvider {

    private final MerchantClient merchantClient;

    @Override
    public List<Long> findAllMerchantIds() {
        var response = merchantClient.listMerchantIds();
        if (response == null || response.getData() == null) {
            return Collections.emptyList();
        }
        return response.getData();
    }
}
