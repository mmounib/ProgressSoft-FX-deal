package com.progressoft.fxdeal.deal;

import com.progressoft.fxdeal.deal.api.DealImportSummary;
import com.progressoft.fxdeal.deal.api.DealProcessingResult;
import com.progressoft.fxdeal.deal.api.DealProcessingStatus;
import com.progressoft.fxdeal.deal.api.DealRequest;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class DealImportService {

    private static final Logger log = LoggerFactory.getLogger(DealImportService.class);

    private final DealRepository dealRepository;
    private final TransactionTemplate transactionTemplate;

    public DealImportService(DealRepository dealRepository, PlatformTransactionManager transactionManager) {
        this.dealRepository = dealRepository;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public DealImportSummary importDeals(List<DealRequest> requests) {
        Objects.requireNonNull(requests, "requests must not be null");
        List<DealProcessingResult> results = new ArrayList<>(requests.size());
        int accepted = 0;
        int duplicates = 0;
        int failed = 0;

        for (DealRequest request : requests) {
            DealProcessingResult result = processSingleDeal(request);
            results.add(result);
            if (result.status() == DealProcessingStatus.ACCEPTED) {
                accepted++;
            } else if (result.status() == DealProcessingStatus.DUPLICATE) {
                duplicates++;
            } else {
                failed++;
            }
        }

        return new DealImportSummary(requests.size(), accepted, duplicates, failed, results);
    }

    private DealProcessingResult processSingleDeal(DealRequest request) {
        if (request == null) {
            return new DealProcessingResult(null, DealProcessingStatus.INVALID, "Deal entry is null");
        }
        try {
            validateBusinessRules(request);
        } catch (IllegalArgumentException validationError) {
            log.warn("Invalid deal [{}]: {}", request.dealUniqueId(), validationError.getMessage());
            return new DealProcessingResult(request.dealUniqueId(), DealProcessingStatus.INVALID,
                    validationError.getMessage());
        }

        try {
            DealProcessingResult persisted = transactionTemplate.execute(status -> persistDeal(request));
            if (persisted == null) {
                return new DealProcessingResult(request.dealUniqueId(), DealProcessingStatus.ERROR,
                        "Transaction returned empty result");
            }
            return persisted;
        } catch (DataIntegrityViolationException ex) {
            log.warn("Duplicate deal [{}] detected at database-level", request.dealUniqueId());
            return new DealProcessingResult(request.dealUniqueId(), DealProcessingStatus.DUPLICATE,
                    "Deal already imported");
        } catch (Exception ex) {
            log.error("Unexpected error while importing deal [{}]", request.dealUniqueId(), ex);
            return new DealProcessingResult(request.dealUniqueId(), DealProcessingStatus.ERROR,
                    "Unexpected error: " + ex.getMessage());
        }
    }

    private DealProcessingResult persistDeal(DealRequest request) {
        String normalizedId = normalize(request.dealUniqueId());

        if (dealRepository.existsByDealUniqueId(normalizedId)) {
            log.info("Skipping duplicate deal [{}]", normalizedId);
            return new DealProcessingResult(normalizedId, DealProcessingStatus.DUPLICATE,
                    "Deal already imported");
        }

        Deal deal = new Deal();
        deal.setDealUniqueId(normalizedId);
        deal.setFromCurrencyIso(request.fromCurrencyIso());
        deal.setToCurrencyIso(request.toCurrencyIso());
        deal.setDealTimestamp(request.dealTimestamp());
        deal.setAmount(request.amount());
        deal.setCreatedAt(Instant.now());
        deal.setId(UUID.randomUUID());

        dealRepository.save(deal);
        log.info("Imported deal [{}]", normalizedId);
        return new DealProcessingResult(normalizedId, DealProcessingStatus.ACCEPTED, null);
    }

    private void validateBusinessRules(DealRequest request) {
        if (request.dealUniqueId() == null || request.dealUniqueId().isBlank()) {
            throw new IllegalArgumentException("dealUniqueId is required");
        }
        if (request.fromCurrencyIso() == null || request.toCurrencyIso() == null) {
            throw new IllegalArgumentException("Currency codes are required");
        }
        if (request.dealTimestamp() == null) {
            throw new IllegalArgumentException("dealTimestamp is required");
        }
        if (request.dealTimestamp().isAfter(Instant.now().plusSeconds(60))) {
            throw new IllegalArgumentException("dealTimestamp cannot be in the future");
        }
        if (request.fromCurrencyIso() != null && request.fromCurrencyIso().equals(request.toCurrencyIso())) {
            throw new IllegalArgumentException("fromCurrencyIso and toCurrencyIso must differ");
        }
        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be greater than zero");
        }
    }

    private String normalize(String value) {
        return value == null ? null : value.trim();
    }
}
