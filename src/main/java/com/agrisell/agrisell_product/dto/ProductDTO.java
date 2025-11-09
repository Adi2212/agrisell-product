package com.agrisell.agrisell_product.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDTO {
    private Long id;
    private String name;
    private String description;
    private Double price;
    private String category;
    private String imageUrl;
    private int stockQuantity;
    // 👇 Extra details fetched from Auth Service
    private Long userId;     
    private String addedBy;        
    private String addedByEmail;   
}
