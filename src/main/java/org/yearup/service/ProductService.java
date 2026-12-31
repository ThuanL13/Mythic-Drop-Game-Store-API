package org.yearup.service;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import org.yearup.repository.CategoryRepository;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService
{
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository)
    {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Product> search(Integer categoryId, BigDecimal minPrice, BigDecimal maxPrice, String subCategory)
    {
        if ((minPrice != null && minPrice.signum() < 0) ||
                (maxPrice != null && maxPrice.signum() < 0) ||
                (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid price range");
        }
        List<Product> products = categoryId != null
                ? productRepository.findByCategoryId(categoryId)
                : productRepository.findAll();

        return products.stream()
                       .filter(p -> minPrice == null || p.getPrice().compareTo(minPrice) >= 0)
                       .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
                       .filter(p -> subCategory == null || subCategory.equalsIgnoreCase(p.getSubCategory()))
                       .toList();
    }

    public List<Product> listByCategoryId(int categoryId)
    {
        return productRepository.findByCategoryId(categoryId);
    }

    public Product getById(int productId)
    {
        return productRepository.findById(productId).orElse(null);
    }

    public Product create(Product product)
    {
        validate(product);
        product.setProductId(0);
        return productRepository.save(product);
    }

    @Transactional
    public Product update(int productId, Product product)
    {
        Product existing = productRepository.findByIdForUpdate(productId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        validate(product);
        existing.setName(product.getName());
        existing.setPrice(product.getPrice());
        existing.setCategoryId(product.getCategoryId());
        existing.setDescription(product.getDescription());
        existing.setSubCategory(product.getSubCategory());
        existing.setStock(product.getStock());
        existing.setFeatured(product.isFeatured());
        existing.setImageUrl(product.getImageUrl());
        return productRepository.save(existing);
    }

    private void validate(Product p) {
        if (p == null || p.getName() == null || p.getName().isBlank() ||
                p.getName().length() > 100 || p.getPrice() == null ||
                p.getPrice().signum() < 0 || p.getPrice().stripTrailingZeros().scale() > 2 ||
                p.getPrice().compareTo(new BigDecimal("99999999.99")) > 0 ||
                p.getStock() < 0 ||
                (p.getSubCategory() != null && p.getSubCategory().length() > 20) ||
                (p.getImageUrl() != null && p.getImageUrl().length() > 200) ||
                (p.getDescription() != null && p.getDescription().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 65535)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid product information");
        }
        if (p.getCategoryId() <= 0 || !categoryRepository.existsById(p.getCategoryId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category does not exist");
        }
    }

    public void delete(int productId)
    {
        productRepository.deleteById(productId);
    }
}
