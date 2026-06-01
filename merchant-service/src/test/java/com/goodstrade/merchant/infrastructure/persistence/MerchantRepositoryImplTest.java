package com.goodstrade.merchant.infrastructure.persistence;

import com.goodstrade.merchant.domain.model.Merchant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MerchantRepositoryImplTest {

    @Mock
    private MerchantMapper merchantMapper;

    @InjectMocks
    private MerchantRepositoryImpl merchantRepository;

    @Test
    void saveAndFind() {
        Merchant merchant = Merchant.create("shop");
        assertThat(merchantRepository.save(merchant)).isSameAs(merchant);
        verify(merchantMapper).insert(merchant);

        Merchant found = Merchant.builder().id(1L).name("shop").build();
        when(merchantMapper.findById(1L)).thenReturn(found);
        assertThat(merchantRepository.findById(1L)).contains(found);
        when(merchantMapper.findById(2L)).thenReturn(null);
        assertThat(merchantRepository.findById(2L)).isEmpty();
    }
}
