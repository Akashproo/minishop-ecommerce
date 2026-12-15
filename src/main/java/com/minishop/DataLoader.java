package com.minishop;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final ProductRepository productRepository;

    public DataLoader(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {

       // productRepository.save(new Product(null, "iPhone", 70000));
        //productRepository.save(new Product(null, "Laptop", 50000));
        //productRepository.save(new Product(null, "Headphones", 3000));
    }
}