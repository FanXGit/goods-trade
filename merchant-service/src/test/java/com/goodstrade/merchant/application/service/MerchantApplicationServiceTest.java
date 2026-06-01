package com.goodstrade.merchant.application.service;

import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.merchant.application.command.CreateMerchantCommand;
import com.goodstrade.merchant.domain.model.Merchant;
import com.goodstrade.merchant.domain.repository.MerchantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MerchantApplicationServiceTest {

    @Mock
    private MerchantRepository merchantRepository;

    @InjectMocks
    private MerchantApplicationService merchantApplicationService;

    @Test
    void createMerchant() {
        CreateMerchantCommand command = new CreateMerchantCommand();
        command.setName("Shop");
        when(merchantRepository.save(any(Merchant.class)))
                .thenReturn(Merchant.builder().id(1L).name("Shop").build());
        assertThat(merchantApplicationService.createMerchant(command).getName()).isEqualTo("Shop");
    }

    @Test
    void getMerchantNotFound() {
        when(merchantRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> merchantApplicationService.getMerchant(1L))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void getMerchantFound() {
        when(merchantRepository.findById(1L))
                .thenReturn(Optional.of(Merchant.builder().id(1L).name("Shop").build()));
        assertThat(merchantApplicationService.getMerchant(1L).getId()).isEqualTo(1L);
    }
}
