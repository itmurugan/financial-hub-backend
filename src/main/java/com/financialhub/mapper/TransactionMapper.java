package com.financialhub.mapper;

import com.financialhub.dto.CreateTransactionRequest;
import com.financialhub.dto.TransactionDTO;
import com.financialhub.dto.UpdateTransactionRequest;
import com.financialhub.entity.Category;
import com.financialhub.entity.Transaction;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring", uses = {CategoryMapper.class})
public interface TransactionMapper {
    
    TransactionDTO toDTO(Transaction transaction);
    
    List<TransactionDTO> toDTOList(List<Transaction> transactions);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Transaction toEntity(CreateTransactionRequest request);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(UpdateTransactionRequest request, @MappingTarget Transaction transaction);
}