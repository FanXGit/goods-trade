package com.goodstrade.account.application.dto;

import com.goodstrade.account.domain.model.MerchantAccount;
import com.goodstrade.account.domain.model.UserAccount;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class AccountDtoTest {

    @Test
    void fromUserAndMerchant() {
        UserAccount user = UserAccount.builder().userId(1L).balance(new BigDecimal("3.00")).build();
        assertThat(AccountDto.fromUser(user).getOwnerId()).isEqualTo(1L);

        MerchantAccount merchant = MerchantAccount.builder().merchantId(2L).balance(new BigDecimal("4.00")).build();
        assertThat(AccountDto.fromMerchant(merchant).getOwnerId()).isEqualTo(2L);
    }
}
