package com.txnengine.mapper;

import com.txnengine.dto.request.TransactionIngestRequest;
import com.txnengine.dto.response.TransactionResponse;
import com.txnengine.entity.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Transaction toEntity(TransactionIngestRequest request);

    @Mapping(target = "id", source = "entity.id")
    @Mapping(target = "merchantName", source = "entity.merchantName")
    @Mapping(target = "amount", source = "entity.amount")
    @Mapping(target = "currency", source = "entity.currency")
    @Mapping(target = "transactionDate", source = "entity.transactionDate")
    @Mapping(target = "source", source = "entity.source")
    @Mapping(target = "category", source = "category")
    @Mapping(target = "subCategory", source = "subCategory")
    TransactionResponse toResponse(Transaction entity, String category, String subCategory);
}
