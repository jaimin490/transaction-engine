package com.txnengine.service;

import com.txnengine.dto.response.CategorizationResult;
import com.txnengine.entity.MerchantCategory;
import com.txnengine.repository.MerchantCategoryRepository;
import com.txnengine.strategy.CategorizationStrategy;
import com.txnengine.service.impl.CategorizationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategorizationServiceTest {

    private CategorizationStrategy ruleBasedStrategy;
    private CategorizationStrategy fallbackLlmStrategy;
    private MerchantCategoryRepository merchantCategoryRepository;
    private CategorizationService categorizationService;

    @BeforeEach
    void setUp() {
        ruleBasedStrategy = mock(CategorizationStrategy.class);
        fallbackLlmStrategy = mock(CategorizationStrategy.class);
        merchantCategoryRepository = mock(MerchantCategoryRepository.class);

        when(ruleBasedStrategy.getStrategyName()).thenReturn("RULE_BASED");
        when(fallbackLlmStrategy.getStrategyName()).thenReturn("LLM_FALLBACK");

        List<CategorizationStrategy> strategies = Arrays.asList(ruleBasedStrategy, fallbackLlmStrategy);
        categorizationService = new CategorizationServiceImpl(strategies, merchantCategoryRepository);
    }

    @Test
    void whenRuleBasedMatches_thenFallbackNotInvoked() {
        String merchant = "UBER TRIP";
        CategorizationResult ruleResult = new CategorizationResult("Transport", "Rideshare", BigDecimal.valueOf(1.00), "RULE_BASED");

        when(ruleBasedStrategy.categorize(merchant)).thenReturn(Optional.of(ruleResult));
        when(merchantCategoryRepository.findByMerchantName(merchant)).thenReturn(Optional.empty());

        categorizationService.categorizeMerchant(merchant);

        verify(ruleBasedStrategy, times(1)).categorize(merchant);
        verifyNoInteractions(fallbackLlmStrategy);
        verify(merchantCategoryRepository, times(1)).save(any(MerchantCategory.class));
    }

    @Test
    void whenRuleBasedEmptyAndFallbackMatches_thenPersistsLlmFallback() {
        String merchant = "UNKNOWN TAXI";
        CategorizationResult llmResult = new CategorizationResult("Transport", "Taxi", BigDecimal.valueOf(0.85), "LLM_FALLBACK");

        when(ruleBasedStrategy.categorize(merchant)).thenReturn(Optional.empty());
        when(fallbackLlmStrategy.categorize(merchant)).thenReturn(Optional.of(llmResult));
        when(merchantCategoryRepository.findByMerchantName(merchant)).thenReturn(Optional.empty());

        categorizationService.categorizeMerchant(merchant);

        verify(ruleBasedStrategy, times(1)).categorize(merchant);
        verify(fallbackLlmStrategy, times(1)).categorize(merchant);

        ArgumentCaptor<MerchantCategory> captor = ArgumentCaptor.forClass(MerchantCategory.class);
        verify(merchantCategoryRepository).save(captor.capture());
        MerchantCategory saved = captor.getValue();

        assertEquals(merchant, saved.getMerchantName());
        assertEquals("Transport", saved.getCategory());
        assertEquals("Taxi", saved.getSubCategory());
        assertEquals(BigDecimal.valueOf(0.85), saved.getConfidenceScore());
        assertEquals("LLM_FALLBACK", saved.getStrategyUsed());
    }

    @Test
    void whenBothStrategiesEmpty_thenRemainsUncategorised() {
        String merchant = "MYSTERY SHOP";

        when(ruleBasedStrategy.categorize(merchant)).thenReturn(Optional.empty());
        when(fallbackLlmStrategy.categorize(merchant)).thenReturn(Optional.empty());
        when(merchantCategoryRepository.findByMerchantName(merchant)).thenReturn(Optional.empty());

        categorizationService.categorizeMerchant(merchant);

        verify(ruleBasedStrategy, times(1)).categorize(merchant);
        verify(fallbackLlmStrategy, times(1)).categorize(merchant);

        ArgumentCaptor<MerchantCategory> captor = ArgumentCaptor.forClass(MerchantCategory.class);
        verify(merchantCategoryRepository).save(captor.capture());
        MerchantCategory saved = captor.getValue();

        assertEquals(merchant, saved.getMerchantName());
        assertNull(saved.getCategory());
        assertNull(saved.getStrategyUsed());
    }

    @Test
    void whenMerchantNameBlank_thenHandledGracefully() {
        categorizationService.categorizeMerchant("   ");
        verifyNoInteractions(ruleBasedStrategy);
        verifyNoInteractions(fallbackLlmStrategy);
        verifyNoInteractions(merchantCategoryRepository);
    }

    @Test
    void whenFallbackThrowsException_thenContinuesAndSavesNull() {
        String merchant = "ERROR PRONE CORP";

        when(ruleBasedStrategy.categorize(merchant)).thenReturn(Optional.empty());
        when(fallbackLlmStrategy.categorize(merchant)).thenThrow(new RuntimeException("API Failure"));
        when(merchantCategoryRepository.findByMerchantName(merchant)).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> categorizationService.categorizeMerchant(merchant));

        verify(ruleBasedStrategy, times(1)).categorize(merchant);
        verify(fallbackLlmStrategy, times(1)).categorize(merchant);

        ArgumentCaptor<MerchantCategory> captor = ArgumentCaptor.forClass(MerchantCategory.class);
        verify(merchantCategoryRepository).save(captor.capture());
        MerchantCategory saved = captor.getValue();

        assertEquals(merchant, saved.getMerchantName());
        assertNull(saved.getCategory());
    }
}
