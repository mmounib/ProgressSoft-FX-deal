package com.progressoft.fxdeal.deal;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DealRepository extends JpaRepository<Deal, UUID> {

    boolean existsByDealUniqueId(String dealUniqueId);
}
