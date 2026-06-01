package com.goodstrade.merchant.infrastructure.persistence;

import com.goodstrade.merchant.domain.model.Merchant;
import com.goodstrade.merchant.domain.repository.MerchantRepository;
import com.goodstrade.merchant.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class MerchantRepositoryIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MerchantRepository merchantRepository;

    @Test
    void saveAndFind() {
        Merchant saved = merchantRepository.save(Merchant.create("repo-shop"));
        assertThat(saved.getId()).isNotNull();
        Merchant found = merchantRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getName()).isEqualTo("repo-shop");
    }
}
