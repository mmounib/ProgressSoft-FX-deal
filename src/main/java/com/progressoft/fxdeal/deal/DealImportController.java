package com.progressoft.fxdeal.deal;

import com.progressoft.fxdeal.deal.api.DealImportRequest;
import com.progressoft.fxdeal.deal.api.DealImportSummary;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/deals")
@Validated
public class DealImportController {

    private final DealImportService dealImportService;

    public DealImportController(DealImportService dealImportService) {
        this.dealImportService = dealImportService;
    }

    @PostMapping("/import")
    public ResponseEntity<DealImportSummary> importDeals(@Valid @RequestBody DealImportRequest request) {
        DealImportSummary summary = dealImportService.importDeals(request.deals());
        return ResponseEntity.ok(summary);
    }
}
