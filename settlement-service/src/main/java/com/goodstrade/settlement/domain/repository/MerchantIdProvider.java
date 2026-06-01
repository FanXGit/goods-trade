package com.goodstrade.settlement.domain.repository;

import java.util.List;

public interface MerchantIdProvider {

    List<Long> findAllMerchantIds();
}
