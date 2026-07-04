package com.txnengine.service.impl;

import com.txnengine.dto.response.CategorizationResult;
import com.txnengine.entity.MerchantCategory;
import com.txnengine.repository.MerchantCategoryRepository;
import com.txnengine.service.CategorizationService;
import com.txnengine.strategy.CategorizationStrategy;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategorizationServiceImpl implements CategorizationService {

      private static final Logger log = LoggerFactory.getLogger(CategorizationServiceImpl.class);

      private final List<CategorizationStrategy> strategies;
      private final MerchantCategoryRepository merchantCategoryRepository;

      @Override
      @Transactional
      public void categorizeMerchant(String merchantName) {
          if (merchantName == null || merchantName.isBlank()) {
              log.warn("Cannot categorize null or blank merchant name");
              return;
          }

          Optional<CategorizationResult> resultOpt = Optional.empty();
          for (CategorizationStrategy strategy : strategies) {
              try {
                  resultOpt = strategy.categorize(merchantName);
                  if (resultOpt.isPresent()) {
                      break;
                  }
              } catch (Exception e) {
                  log.warn("Strategy '{}' failed for merchant '{}': {}", strategy.getStrategyName(), merchantName, e.getMessage());
              }
          }

          MerchantCategory merchantCategory = merchantCategoryRepository.findByMerchantName(merchantName)
                  .orElseGet(() -> MerchantCategory.builder().merchantName(merchantName).build());

          if (resultOpt.isPresent()) {
              CategorizationResult res = resultOpt.get();
              merchantCategory.setCategory(res.getCategory());
              merchantCategory.setSubCategory(res.getSubCategory());
              merchantCategory.setConfidenceScore(res.getConfidence());
              merchantCategory.setStrategyUsed(res.getStrategyUsed());
              merchantCategory.setCategorisedAt(LocalDateTime.now());
              log.info("Merchant '{}' successfully categorised using strategy '{}' -> Category: {}", merchantName, res.getStrategyUsed(), res.getCategory());
          } else {
              log.warn("No categorization strategy matched for merchant '{}'. Leaving uncategorised.", merchantName);
              merchantCategory.setCategory(null);
              merchantCategory.setSubCategory(null);
              merchantCategory.setConfidenceScore(null);
              merchantCategory.setStrategyUsed(null);
              merchantCategory.setCategorisedAt(LocalDateTime.now());
          }

          merchantCategoryRepository.save(merchantCategory);
      }
}
