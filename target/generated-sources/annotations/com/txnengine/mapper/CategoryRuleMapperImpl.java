package com.txnengine.mapper;

import com.txnengine.dto.request.CategoryRuleRequest;
import com.txnengine.dto.response.CategoryRuleResponse;
import com.txnengine.entity.CategoryRule;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-04T22:39:05+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.10 (Oracle Corporation)"
)
@Component
public class CategoryRuleMapperImpl implements CategoryRuleMapper {

    @Override
    public CategoryRule toEntity(CategoryRuleRequest request) {
        if ( request == null ) {
            return null;
        }

        CategoryRule.CategoryRuleBuilder categoryRule = CategoryRule.builder();

        categoryRule.keyword( request.getKeyword() );
        categoryRule.category( request.getCategory() );
        categoryRule.subCategory( request.getSubCategory() );
        categoryRule.priority( request.getPriority() );
        categoryRule.isActive( request.getIsActive() );

        return categoryRule.build();
    }

    @Override
    public CategoryRuleResponse toResponse(CategoryRule entity) {
        if ( entity == null ) {
            return null;
        }

        Long id = null;
        String keyword = null;
        String category = null;
        String subCategory = null;
        Integer priority = null;
        Boolean isActive = null;
        LocalDateTime createdAt = null;
        LocalDateTime updatedAt = null;

        id = entity.getId();
        keyword = entity.getKeyword();
        category = entity.getCategory();
        subCategory = entity.getSubCategory();
        priority = entity.getPriority();
        isActive = entity.getIsActive();
        createdAt = entity.getCreatedAt();
        updatedAt = entity.getUpdatedAt();

        CategoryRuleResponse categoryRuleResponse = new CategoryRuleResponse( id, keyword, category, subCategory, priority, isActive, createdAt, updatedAt );

        return categoryRuleResponse;
    }

    @Override
    public List<CategoryRuleResponse> toResponseList(List<CategoryRule> entities) {
        if ( entities == null ) {
            return null;
        }

        List<CategoryRuleResponse> list = new ArrayList<CategoryRuleResponse>( entities.size() );
        for ( CategoryRule categoryRule : entities ) {
            list.add( toResponse( categoryRule ) );
        }

        return list;
    }
}
