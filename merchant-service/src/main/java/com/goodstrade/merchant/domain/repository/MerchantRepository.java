package com.goodstrade.merchant.domain.repository;

import com.goodstrade.merchant.domain.model.Merchant;

import java.util.Optional;

public interface MerchantRepository {

    Merchant save(Merchant merchant);

    Optional<Merchant> findById(Long id);
}
