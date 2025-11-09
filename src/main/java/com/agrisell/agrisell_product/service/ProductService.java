package com.agrisell.agrisell_product.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.agrisell.agrisell_product.client.AuthClient;
import com.agrisell.agrisell_product.dto.AddProductDTO;
import com.agrisell.agrisell_product.dto.ProductDTO;
import com.agrisell.agrisell_product.model.Product;
import com.agrisell.agrisell_product.repository.ProductRepository;
import com.agrisell.agrisell_product.security.JwtUtil;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

	private final ProductRepository productRepo;
	private final JwtUtil jwtUtil;
	private final ModelMapper mapper;
	private final AuthClient authClient;

	/**
	 * ✅ Add new product
	 */
	@Transactional
	public ProductDTO addProduct(AddProductDTO dto, HttpServletRequest request) {
		String token = extractToken(request);
		Long userId = jwtUtil.extractUserId(token);

		// map incoming DTO -> Entity
		Product product = mapper.map(dto, Product.class);
		product.setUserId(userId);

		// save to DB
		Product saved = productRepo.save(product);
		// map entity -> response DTO
		ProductDTO response = mapper.map(saved, ProductDTO.class);
		// fetch user info from auth service
		try {
			// Fetch user info from Auth Service using Feign client
			Map<String, Object> userData = authClient.getUserById(product.getUserId());

			// Extract fields safely
			String name = (String) userData.getOrDefault("name", "Unknown");
			String email = (String) userData.getOrDefault("email", "");

			// Attach user details to DTO
			response.setAddedBy(name);
			response.setAddedByEmail(email);

		} catch (Exception e) {
			// Fallback if Auth Service is down or unreachable
			response.setAddedBy("Unknown");
			response.setAddedByEmail("N/A");

		}

		

		return response;
	}

	/**
	 * ✅ Update existing product
	 */
	@Transactional
	public ProductDTO updateProduct(Long id, AddProductDTO dto, HttpServletRequest request) {
		Product product = productRepo.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));

		product.setName(dto.getName());
		product.setDescription(dto.getDescription());
		product.setPrice(dto.getPrice());
		product.setCategory(dto.getCategory());
		product.setImageUrl(dto.getImageUrl());
		product.setStockQuantity(dto.getStockQuantity());

		Product updated = productRepo.save(product);

		ProductDTO response = mapper.map(updated, ProductDTO.class);
		return response;
	}

	/**
	 * ✅ Delete product
	 */
	@Transactional
	public void deleteProduct(Long id, HttpServletRequest request) {
		if (!productRepo.existsById(id)) {
			throw new RuntimeException("Product not found");
		}
		productRepo.deleteById(id);
	}

	/**
	 * ✅ Get all products
	 */
	public List<ProductDTO> getAllProducts() {
		return productRepo.findAll().stream().map(product -> {
			// Map basic fields
			ProductDTO dto = mapper.map(product, ProductDTO.class);

			try {
				// Fetch user info from Auth Service using Feign client
				Map<String, Object> userData = authClient.getUserById(product.getUserId());

				// Extract fields safely
				String name = (String) userData.getOrDefault("name", "Unknown");
				String email = (String) userData.getOrDefault("email", "");

				// Attach user details to DTO
				dto.setAddedBy(name);
				dto.setAddedByEmail(email);

			} catch (Exception e) {
				// Fallback if Auth Service is down or unreachable
				dto.setAddedBy("Unknown");
				dto.setAddedByEmail("N/A");

			}

			return dto;
		}).collect(Collectors.toList());
	}

	/**
	 * ✅ Get product by ID
	 */
	public ProductDTO getProductById(Long id) {
		Product product = productRepo.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));

		ProductDTO dto = mapper.map(product, ProductDTO.class);
		try {
			Map<String, Object> userData = authClient.getUserById(product.getUserId());
			dto.setAddedBy((String) userData.get("name"));
		} catch (Exception e) {
			dto.setAddedBy("Unknown");
		}

		return dto;
	}

	/**
	 * ✅ Helper method to extract JWT token from request header
	 */
	private String extractToken(HttpServletRequest request) {
		String header = request.getHeader("Authorization");
		if (header != null && header.startsWith("Bearer ")) {
			return header.substring(7);
		}
		throw new RuntimeException("Missing or invalid Authorization header");
	}
}
