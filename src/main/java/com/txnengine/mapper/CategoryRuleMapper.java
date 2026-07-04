package com.txnengine.mapper;

import com.txnengine.dto.request.CategoryRuleRequest;
import com.txnengine.dto.response.CategoryRuleResponse;
import com.txnengine.entity.CategoryRule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryRuleMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    CategoryRule toEntity(CategoryRuleRequest request);

    CategoryRuleResponse toResponse(CategoryRule entity);

    List<CategoryRuleResponse> toResponseList(List<CategoryRule> entities);
}
