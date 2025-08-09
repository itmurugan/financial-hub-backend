package com.financialhub.mapper;

import com.financialhub.dto.CategoryDTO;
import com.financialhub.entity.Category;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-08-09T20:34:37+0800",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.5 (OpenLogic)"
)
@Component
public class CategoryMapperImpl implements CategoryMapper {

    @Override
    public CategoryDTO toDTO(Category category) {
        if ( category == null ) {
            return null;
        }

        CategoryDTO.CategoryDTOBuilder categoryDTO = CategoryDTO.builder();

        categoryDTO.id( category.getId() );
        categoryDTO.name( category.getName() );
        categoryDTO.color( category.getColor() );
        categoryDTO.type( category.getType() );
        categoryDTO.createdAt( category.getCreatedAt() );
        categoryDTO.updatedAt( category.getUpdatedAt() );

        return categoryDTO.build();
    }

    @Override
    public List<CategoryDTO> toDTOList(List<Category> categories) {
        if ( categories == null ) {
            return null;
        }

        List<CategoryDTO> list = new ArrayList<CategoryDTO>( categories.size() );
        for ( Category category : categories ) {
            list.add( toDTO( category ) );
        }

        return list;
    }

    @Override
    public Category toEntity(CategoryDTO categoryDTO) {
        if ( categoryDTO == null ) {
            return null;
        }

        Category.CategoryBuilder category = Category.builder();

        category.name( categoryDTO.getName() );
        category.color( categoryDTO.getColor() );
        category.type( categoryDTO.getType() );

        return category.build();
    }

    @Override
    public void updateEntityFromDTO(CategoryDTO categoryDTO, Category category) {
        if ( categoryDTO == null ) {
            return;
        }

        if ( categoryDTO.getName() != null ) {
            category.setName( categoryDTO.getName() );
        }
        if ( categoryDTO.getColor() != null ) {
            category.setColor( categoryDTO.getColor() );
        }
        if ( categoryDTO.getType() != null ) {
            category.setType( categoryDTO.getType() );
        }
    }
}
