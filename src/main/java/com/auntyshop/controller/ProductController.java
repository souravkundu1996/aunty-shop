package com.auntyshop.controller;

import com.auntyshop.model.Product;
import com.auntyshop.model.ProductResponse;
import com.auntyshop.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductResponse> addProduct(
            @RequestParam("name") String name,
            @RequestParam("price") BigDecimal price,
            @RequestParam("category") String category,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "image", required = false) MultipartFile image,
            HttpServletRequest request) {

        log.info("POST /api/products - name='{}', category='{}', price={}, hasImage={}, ip={}",
                name, category, price, (image != null && !image.isEmpty()), request.getRemoteAddr());
        try {
            Product product = productService.addProduct(name, description, price, category, image);
            String baseUrl = getBaseUrl(request);
            log.info("Product created - id={}, name='{}'", product.getId(), product.getName());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(productService.toResponse(product, baseUrl));
        } catch (IOException e) {
            log.error("Failed to save product - name='{}': {}", name, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts(
            @RequestParam(value = "category", required = false) String category,
            HttpServletRequest request) {

        log.debug("GET /api/products - category='{}', ip={}", category, request.getRemoteAddr());
        String baseUrl = getBaseUrl(request);
        List<Product> products = (category != null && !category.isBlank())
                ? productService.getByCategory(category)
                : productService.getAllProducts();

        log.debug("Returning {} products", products.size());
        List<ProductResponse> response = products.stream()
                .map(p -> productService.toResponse(p, baseUrl))
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProduct(
            @PathVariable Long id,
            HttpServletRequest request) {
        log.debug("GET /api/products/{}", id);
        try {
            Product product = productService.getById(id);
            return ResponseEntity.ok(productService.toResponse(product, getBaseUrl(request)));
        } catch (RuntimeException e) {
            log.warn("Product not found - id={}", id);
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "price", required = false) BigDecimal price,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "image", required = false) MultipartFile image,
            HttpServletRequest request) {

        log.info("PUT /api/products/{} - name='{}', category='{}', price={}", id, name, category, price);
        try {
            Product updated = productService.updateProduct(id, name, description, price, category, image);
            log.info("Product updated - id={}", id);
            return ResponseEntity.ok(productService.toResponse(updated, getBaseUrl(request)));
        } catch (RuntimeException e) {
            log.warn("Product not found for update - id={}", id);
            return ResponseEntity.notFound().build();
        } catch (IOException e) {
            log.error("Failed to update product image - id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable Long id) {
        log.info("DELETE /api/products/{}", id);
        try {
            productService.deleteProduct(id);
            log.info("Product deleted - id={}", id);
            return ResponseEntity.ok(Map.of("message", "Product deleted successfully"));
        } catch (RuntimeException e) {
            log.warn("Product not found for deletion - id={}", id);
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/image/{fileName:.+}")
    public ResponseEntity<Resource> getImage(@PathVariable String fileName) {
        log.debug("GET /api/products/image/{}", fileName);
        try {
            Path imagePath = productService.getImagePath(fileName);
            Resource resource = new UrlResource(imagePath.toUri());
            if (!resource.exists()) {
                log.warn("Image not found: {}", fileName);
                return ResponseEntity.notFound().build();
            }
            String contentType = "image/jpeg";
            String lower = fileName.toLowerCase();
            if (lower.endsWith(".png"))  contentType = "image/png";
            if (lower.endsWith(".webp")) contentType = "image/webp";
            if (lower.endsWith(".gif"))  contentType = "image/gif";
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CACHE_CONTROL, "max-age=86400")
                    .body(resource);
        } catch (MalformedURLException e) {
            log.error("Malformed image URL: {}", fileName, e);
            return ResponseEntity.badRequest().build();
        }
    }

    private String getBaseUrl(HttpServletRequest request) {
        return request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
    }
}
