package com.txnengine.repository;

import com.txnengine.entity.CategoryRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRuleRepository extends JpaRepository<CategoryRule, Long> {

    List<CategoryRule> findByIsActiveTrueOrderByPriorityAsc();

    @Query("SELECT r FROM CategoryRule r WHERE LOWER(r.keyword) = LOWER(:keyword)")
    Optional<CategoryRule> findByKeywordIgnoreCase(@Param("keyword") String keyword);
}
