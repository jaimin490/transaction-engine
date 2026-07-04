package com.txnengine.repository;

import com.txnengine.entity.MerchantCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MerchantCategoryRepository extends JpaRepository<MerchantCategory, Long> {
    Optional<MerchantCategory> findByMerchantName(String merchantName);
}
