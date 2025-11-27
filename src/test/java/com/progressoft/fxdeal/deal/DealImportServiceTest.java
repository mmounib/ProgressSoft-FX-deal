package com.progressoft.fxdeal.deal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.progressoft.fxdeal.deal.api.DealImportSummary;
import com.progressoft.fxdeal.deal.api.DealRequest;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;

class DealImportServiceTest {

    @Mock
    private DealRepository dealRepository;

    private DealImportService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new DealImportService(dealRepository, new NoOpTransactionManager());
    }

    @Test
    void shouldPersistValidDeal() {
        when(dealRepository.existsByDealUniqueId("ID-1")).thenReturn(false);

        DealImportSummary summary = service.importDeals(List.of(sampleDeal("ID-1", "USD", "EUR")));

        assertThat(summary.accepted()).isEqualTo(1);
        assertThat(summary.duplicates()).isZero();
        assertThat(summary.failed()).isZero();
        verify(dealRepository).save(any(Deal.class));
    }

    @Test
    void shouldSkipDuplicateDeal() {
        when(dealRepository.existsByDealUniqueId("ID-1")).thenReturn(true);

        DealImportSummary summary = service.importDeals(List.of(sampleDeal("ID-1", "USD", "EUR")));

        assertThat(summary.accepted()).isZero();
        assertThat(summary.duplicates()).isEqualTo(1);
        assertThat(summary.failed()).isZero();
        verify(dealRepository).existsByDealUniqueId("ID-1");
        verifyNoMoreInteractions(dealRepository);
    }

    @Test
    void shouldFlagInvalidDealWhenCurrenciesMatch() {
        DealImportSummary summary = service.importDeals(List.of(sampleDeal("ID-99", "USD", "USD")));

        assertThat(summary.accepted()).isZero();
        assertThat(summary.failed()).isEqualTo(1);
        assertThat(summary.results()).first().satisfies(result -> {
            assertThat(result.status().name()).isEqualTo("INVALID");
        });
    }

    private DealRequest sampleDeal(String id, String from, String to) {
        return new DealRequest(id, from, to, Instant.parse("2024-01-01T10:15:30Z"), BigDecimal.valueOf(1000));
    }

    private static class NoOpTransactionManager extends AbstractPlatformTransactionManager {

        @Override
        protected Object doGetTransaction() {
            return new Object();
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) {
            // no-op
        }

        @Override
        protected void doCommit(DefaultTransactionStatus status) {
            // no-op
        }

        @Override
        protected void doRollback(DefaultTransactionStatus status) {
            // no-op
        }
    }
}
