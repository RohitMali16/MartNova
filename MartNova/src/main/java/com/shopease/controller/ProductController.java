package com.shopease.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.shopease.entity.Product;
import com.shopease.service.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
public class ProductController 
{
    private final ProductService service;

    public ProductController(ProductService service) 
    {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product add(@Valid @RequestBody Product product) 
    {
        return service.add(product);
    }

    @GetMapping
    public List<Product> all()
    { 
    	return service.all(); 
    }

    @GetMapping("/{id}")
    public Product byId(@PathVariable Long id) 
    { 
    	return service.byId(id); 
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @Valid @RequestBody Product product) 
    {
        return service.update(id, product);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) 
    { 
    	service.delete(id); 
    }

    @GetMapping("/search")
    public List<Product> search(@RequestParam(defaultValue = "") String name) 
    {
        return service.search(name);
    }

    @GetMapping("/low-stock")
    public List<Product> lowStock() 
    { 
    	return service.lowStock(); 
    }
}
