package com.auntyshop.model;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * What the API sends back to the frontend.
 * imageUrl is the full URL to fetch the image, built from imageFileName.
 */
@Data
public class ProductResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String category;
    private String imageUrl;       // e.g. http://localhost:8080/api/products/image/uuid_cake.jpg
    private LocalDateTime createdAt;

    public static ProductResponse from(Product product, String baseUrl) {
        ProductResponse res = new ProductResponse();
        res.setId(product.getId());
        res.setName(product.getName());
        res.setDescription(product.getDescription());
        res.setPrice(product.getPrice());
        res.setCategory(product.getCategory());
        res.setCreatedAt(product.getCreatedAt());

        if (product.getImageFileName() != null) {
            res.setImageUrl(baseUrl + "/api/products/image/" + product.getImageFileName());
        }
        return res;
    }
}
