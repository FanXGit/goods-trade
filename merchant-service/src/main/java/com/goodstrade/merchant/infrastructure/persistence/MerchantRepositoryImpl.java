package com.goodstrade.merchant.infrastructure.persistence;

import com.goodstrade.merchant.domain.model.Merchant;
import com.goodstrade.merchant.domain.repository.MerchantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MerchantRepositoryImpl implements MerchantRepository {

    private final MerchantMapper merchantMapper;

    @Override
    public Merchant save(Merchant merchant) {
        merchantMapper.insert(merchant);
        return merchant;
    }

    @Override
    public Optional<Merchant> findById(Long id) {
        return Optional.ofNullable(merchantMapper.findById(id));
    }
}
