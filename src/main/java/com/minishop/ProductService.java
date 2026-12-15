package com.minishop;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    public Iterable<Product> getAllProducts() {
        return productRepository.findAll();
    }
    public Product getProduct(Integer id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found"
                ));
    }
    public Product addProduct(Product product) {
        return productRepository.save(product);
    }
    public Product updateProduct(Integer id, Product product) {
        if (!productRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product not found"
            );
        }

        product.id = id;
        return productRepository.save(product);
    }
    public void deleteProduct(Integer id) {
        if (!productRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product not found"
            );
        }

        productRepository.deleteById(id);
    }
    public List<Product> searchProducts(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }
    public List<Product> getProductsByPrice(int max) {
        return productRepository.findByPriceLessThanEqual(max);
    }
    public List<Product> getProductsByMinPrice(int min) {
        return productRepository.findByPriceGreaterThanEqual(min);
    }
    public List<Product> getSortedProducts() {
        return productRepository.findAllByOrderByPriceAsc();
    }
    public List<Product> getProductsSortedDesc() {
        return productRepository.findAllByOrderByPriceDesc();
    }
    public List<Product> exactSearch(String name) {
        return productRepository.findByNameIgnoreCase(name);
    }
    public Page<Product> getProductsPage(Pageable pageable) {
        return productRepository.findAll(pageable);
    }
}