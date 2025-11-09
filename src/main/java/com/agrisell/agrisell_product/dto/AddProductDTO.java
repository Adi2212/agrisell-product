package com.agrisell.agrisell_product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class AddProductDTO {
    private String name;
    private String description;
    private Double price;
    private String category;
    private String imageUrl;
    private int stockQuantity;
}

