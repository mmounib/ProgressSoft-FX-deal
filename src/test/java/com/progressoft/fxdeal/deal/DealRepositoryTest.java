package com.progressoft.fxdeal.deal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
class DealRepositoryTest {

    @Autowired
    private DealRepository dealRepository;

    @Test
    void shouldPersistDeal() {
        Deal saved = dealRepository.save(sampleDeal("ID-1"));
        assertThat(saved.getId()).isNotNull();
    }

    @Test
    void shouldEnforceUniqueDealId() {
        dealRepository.saveAndFlush(sampleDeal("ID-1"));

        assertThatThrownBy(() -> dealRepository.saveAndFlush(sampleDeal("ID-1")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Deal sampleDeal(String businessId) {
        Deal deal = new Deal();
        deal.setDealUniqueId(businessId);
        deal.setFromCurrencyIso("USD");
        deal.setToCurrencyIso("EUR");
        deal.setDealTimestamp(Instant.now());
        deal.setAmount(BigDecimal.TEN);
        deal.setCreatedAt(Instant.now());
        return deal;
    }
}
