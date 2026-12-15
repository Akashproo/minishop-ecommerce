package com.minishop;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/products")
    public Iterable<Product> products() {
        return productService.getAllProducts();
    }

    @PostMapping("/products")
    public Product addProduct(@Valid @RequestBody Product product, HttpSession session) {
        requireAdmin(session);
        return productService.addProduct(product);
    }

    @PutMapping("/products/{id}")
    public Product updateProduct(@PathVariable Integer id,
                                 @Valid @RequestBody Product product,
                                 HttpSession session) {
        requireAdmin(session);
        return productService.updateProduct(id, product);
    }

    @DeleteMapping("/products/{id}")
    public void deleteProduct(@PathVariable Integer id, HttpSession session) {
        requireAdmin(session);
        productService.deleteProduct(id);
    }

    private void requireAdmin(HttpSession session) {
        if (session.getAttribute("userRole") == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in as an administrator.");
        }
        if (!"ADMIN".equals(session.getAttribute("userRole"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator access required.");
        }
    }

    @GetMapping("/products/id/{id}")
    public Product getProduct(@PathVariable Integer id) {
        return productService.getProduct(id);
    }

    @GetMapping("/products/search")
    public List<Product> searchProducts(@RequestParam String name) {
        return productService.searchProducts(name);
    }

    @GetMapping("/products/price")
    public List<Product> getProductsByPrice(@RequestParam int max) {
        return productService.getProductsByPrice(max);
    }

    @GetMapping("/products/min-price")
    public List<Product> getProductsByMinPrice(@RequestParam int min) {
        return productService.getProductsByMinPrice(min);
    }

    @GetMapping("/products/sorted")
    public List<Product> getSortedProducts() {
        return productService.getSortedProducts();
    }

    @GetMapping("/products/sorted-desc")
    public List<Product> getProductsSortedDesc() {
        return productService.getProductsSortedDesc();
    }

    @GetMapping("/products/exact-search")
    public List<Product> exactSearch(@RequestParam String name) {
        return productService.exactSearch(name);
    }

    @GetMapping("/products/page")
    public Page<Product> getProductsPage(Pageable pageable) {
        return productService.getProductsPage(pageable);
    }
}
