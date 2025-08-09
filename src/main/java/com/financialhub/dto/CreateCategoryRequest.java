package com.financialhub.dto;

import com.financialhub.entity.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCategoryRequest {
    
    @NotBlank(message = "Category name is required")
    private String name;
    
    @NotBlank(message = "Category color is required")
    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "Color must be a valid hex color code")
    private String color;
    
    @NotNull(message = "Category type is required")
    private Category.CategoryType type;
}