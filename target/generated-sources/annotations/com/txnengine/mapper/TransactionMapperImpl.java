package com.txnengine.mapper;

import com.txnengine.dto.request.TransactionIngestRequest;
import com.txnengine.dto.response.TransactionResponse;
import com.txnengine.entity.Transaction;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-04T22:39:05+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.10 (Oracle Corporation)"
)
@Component
public class TransactionMapperImpl implements TransactionMapper {

    @Override
    public Transaction toEntity(TransactionIngestRequest request) {
        if ( request == null ) {
            return null;
        }

        Transaction.TransactionBuilder transaction = Transaction.builder();

        transaction.merchantName( request.getMerchantName() );
        transaction.amount( request.getAmount() );
        transaction.currency( request.getCurrency() );
        transaction.transactionDate( request.getTransactionDate() );
        transaction.source( request.getSource() );

        return transaction.build();
    }

    @Override
    public TransactionResponse toResponse(Transaction entity, String category, String subCategory) {
        if ( entity == null && category == null && subCategory == null ) {
            return null;
        }

        TransactionResponse transactionResponse = new TransactionResponse();

        if ( entity != null ) {
            transactionResponse.setId( entity.getId() );
            transactionResponse.setMerchantName( entity.getMerchantName() );
            transactionResponse.setAmount( entity.getAmount() );
            transactionResponse.setCurrency( entity.getCurrency() );
            transactionResponse.setTransactionDate( entity.getTransactionDate() );
            transactionResponse.setSource( entity.getSource() );
        }
        transactionResponse.setCategory( category );
        transactionResponse.setSubCategory( subCategory );

        return transactionResponse;
    }
}
