package com.example.shopapp.dtos.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CategoryDTO {
    @NotEmpty(message = "Category's name cannot be empty")
    private String name;
}
