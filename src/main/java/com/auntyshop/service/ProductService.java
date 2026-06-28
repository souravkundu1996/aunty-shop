package com.auntyshop.service;

import com.auntyshop.model.Product;
import com.auntyshop.model.ProductResponse;
import com.auntyshop.repository.ProductRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(Paths.get(uploadDir));
        log.info("Upload directory ready: {}", Paths.get(uploadDir).toAbsolutePath());
    }

    public Product addProduct(String name, String description, BigDecimal price,
                              String category, MultipartFile imageFile) throws IOException {
        log.info("Adding product - name='{}', category='{}', price={}", name, category, price);
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setCategory(category.toUpperCase());

        if (imageFile != null && !imageFile.isEmpty()) {
            String fileName = saveImage(imageFile);
            product.setImageFileName(fileName);
            log.info("Image saved - file='{}'", fileName);
        } else {
            log.debug("No image provided for product '{}'", name);
        }

        Product saved = productRepository.save(product);
        log.info("Product saved - id={}, name='{}'", saved.getId(), saved.getName());
        return saved;
    }

    public List<Product> getAllProducts() {
        List<Product> products = productRepository.findAll();
        log.debug("Fetched {} products from DB", products.size());
        return products;
    }

    public List<Product> getByCategory(String category) {
        List<Product> products = productRepository.findByCategoryIgnoreCase(category);
        log.debug("Fetched {} products for category='{}'", products.size(), category);
        return products;
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Product not found - id={}", id);
                    return new RuntimeException("Product not found with id: " + id);
                });
    }

    public void deleteProduct(Long id) {
        Product product = getById(id);
        if (product.getImageFileName() != null) {
            try {
                boolean deleted = Files.deleteIfExists(Paths.get(uploadDir, product.getImageFileName()));
                if (deleted) log.info("Image file deleted - file='{}'", product.getImageFileName());
            } catch (IOException e) {
                log.warn("Could not delete image file '{}': {}", product.getImageFileName(), e.getMessage());
            }
        }
        productRepository.deleteById(id);
        log.info("Product deleted - id={}", id);
    }

    public Product updateProduct(Long id, String name, String description, BigDecimal price,
                                 String category, MultipartFile imageFile) throws IOException {
        log.info("Updating product - id={}", id);
        Product product = getById(id);

        if (name != null && !name.isBlank())        product.setName(name);
        if (description != null)                     product.setDescription(description);
        if (price != null)                           product.setPrice(price);
        if (category != null && !category.isBlank()) product.setCategory(category.toUpperCase());

        if (imageFile != null && !imageFile.isEmpty()) {
            if (product.getImageFileName() != null) {
                Files.deleteIfExists(Paths.get(uploadDir, product.getImageFileName()));
                log.debug("Old image removed for product id={}", id);
            }
            product.setImageFileName(saveImage(imageFile));
        }

        Product updated = productRepository.save(product);
        log.info("Product updated - id={}, name='{}'", updated.getId(), updated.getName());
        return updated;
    }

    public Path getImagePath(String fileName) {
        return Paths.get(uploadDir).resolve(fileName).normalize();
    }

    private String saveImage(MultipartFile file) throws IOException {
        String originalName = file.getOriginalFilename();
        String extension = "";
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf("."));
        }
        String fileName = UUID.randomUUID() + extension;
        Path destination = Paths.get(uploadDir).resolve(fileName);
        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
        log.debug("Image written to disk - file='{}', size={}bytes", fileName, file.getSize());
        return fileName;
    }

    public ProductResponse toResponse(Product product, String baseUrl) {
        return ProductResponse.from(product, baseUrl);
    }
}
