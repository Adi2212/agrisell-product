package com.agrisell.agrisell_product.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	private String description;

	private Double price;
	private String category;
	private String imageUrl;
	private int stockQuantity;

	// ✅ Loosely coupled link to user (farmer)
	@Column(nullable = false)
	private Long userId;  // Comes from token
}
