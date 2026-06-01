package com.goodstrade.account.application.dto;

import com.goodstrade.account.domain.model.UserAccount;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class AccountDto {

    private final Long ownerId;
    private final BigDecimal balance;

    public static AccountDto fromUser(UserAccount account) {
        return AccountDto.builder()
                .ownerId(account.getUserId())
                .balance(account.getBalance())
                .build();
    }

    public static AccountDto fromMerchant(com.goodstrade.account.domain.model.MerchantAccount account) {
        return AccountDto.builder()
                .ownerId(account.getMerchantId())
                .balance(account.getBalance())
                .build();
    }
}
