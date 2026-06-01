package com.goodstrade.merchant.application.service;

import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import com.goodstrade.merchant.application.command.CreateMerchantCommand;
import com.goodstrade.merchant.application.dto.MerchantDto;
import com.goodstrade.merchant.domain.model.Merchant;
import com.goodstrade.merchant.domain.repository.MerchantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MerchantApplicationService {

    private final MerchantRepository merchantRepository;

    @Transactional
    public MerchantDto createMerchant(CreateMerchantCommand command) {
        Merchant merchant = Merchant.create(command.getName());
        return MerchantDto.from(merchantRepository.save(merchant));
    }

    @Transactional(readOnly = true)
    public MerchantDto getMerchant(Long merchantId) {
        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "商家不存在"));
        return MerchantDto.from(merchant);
    }
}
