package com.financialhub.mapper;

import com.financialhub.dto.CreateTransactionRequest;
import com.financialhub.dto.TransactionDTO;
import com.financialhub.dto.UpdateTransactionRequest;
import com.financialhub.entity.Transaction;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-08-09T20:34:38+0800",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.5 (OpenLogic)"
)
@Component
public class TransactionMapperImpl implements TransactionMapper {

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public TransactionDTO toDTO(Transaction transaction) {
        if ( transaction == null ) {
            return null;
        }

        TransactionDTO.TransactionDTOBuilder transactionDTO = TransactionDTO.builder();

        transactionDTO.id( transaction.getId() );
        transactionDTO.date( transaction.getDate() );
        transactionDTO.description( transaction.getDescription() );
        transactionDTO.amount( transaction.getAmount() );
        transactionDTO.category( categoryMapper.toDTO( transaction.getCategory() ) );
        transactionDTO.type( transaction.getType() );
        transactionDTO.merchant( transaction.getMerchant() );
        transactionDTO.source( transaction.getSource() );
        transactionDTO.originalCategory( transaction.getOriginalCategory() );
        transactionDTO.createdAt( transaction.getCreatedAt() );
        transactionDTO.updatedAt( transaction.getUpdatedAt() );

        return transactionDTO.build();
    }

    @Override
    public List<TransactionDTO> toDTOList(List<Transaction> transactions) {
        if ( transactions == null ) {
            return null;
        }

        List<TransactionDTO> list = new ArrayList<TransactionDTO>( transactions.size() );
        for ( Transaction transaction : transactions ) {
            list.add( toDTO( transaction ) );
        }

        return list;
    }

    @Override
    public Transaction toEntity(CreateTransactionRequest request) {
        if ( request == null ) {
            return null;
        }

        Transaction.TransactionBuilder transaction = Transaction.builder();

        transaction.date( request.getDate() );
        transaction.description( request.getDescription() );
        transaction.amount( request.getAmount() );
        transaction.type( request.getType() );
        transaction.merchant( request.getMerchant() );
        transaction.source( request.getSource() );
        transaction.originalCategory( request.getOriginalCategory() );

        return transaction.build();
    }

    @Override
    public void updateEntityFromRequest(UpdateTransactionRequest request, Transaction transaction) {
        if ( request == null ) {
            return;
        }

        if ( request.getDate() != null ) {
            transaction.setDate( request.getDate() );
        }
        if ( request.getDescription() != null ) {
            transaction.setDescription( request.getDescription() );
        }
        if ( request.getAmount() != null ) {
            transaction.setAmount( request.getAmount() );
        }
        if ( request.getType() != null ) {
            transaction.setType( request.getType() );
        }
        if ( request.getMerchant() != null ) {
            transaction.setMerchant( request.getMerchant() );
        }
        if ( request.getSource() != null ) {
            transaction.setSource( request.getSource() );
        }
        if ( request.getOriginalCategory() != null ) {
            transaction.setOriginalCategory( request.getOriginalCategory() );
        }
    }
}
