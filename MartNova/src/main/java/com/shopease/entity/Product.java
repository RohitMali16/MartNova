package com.shopease.entity;

import java.math.BigDecimal;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "products")
public class Product 
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Product name is required")
    @Column(nullable = false, length = 120)
    private String name;

    @NotBlank(message = "Category is required")
    @Column(nullable = false, length = 80)
    private String category;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity cannot be negative")
    @Column(nullable = false)
    private Integer quantity;

    @NotNull(message = "Minimum stock is required")
    @Min(value = 0, message = "Minimum stock cannot be negative")
    @Column(nullable = false)
    private Integer minStock;

    public Product()
    {
    	
    }

    public Product(String name, String category, BigDecimal price, Integer quantity, Integer minStock) 
    {
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.minStock = minStock;
    }

    public Long getId() 
    { 
    	return id; 
    }
    
    public void setId(Long id) 
    { 
    	this.id = id; 
    }
    
    public String getName() 
    { 
    	return name; 
    }
    
    public void setName(String name) 
    {
    	this.name = name; 
    }
    
    public String getCategory() 
    { 
    	return category; 
    }
    
    public void setCategory(String category) 
    { 
    	this.category = category; 
    }
    
    public BigDecimal getPrice() 
    { 
    	return price; 
    }
    
    public void setPrice(BigDecimal price) 
    { 
    	this.price = price; 
    }
    
    public Integer getQuantity() 
    {
    	return quantity; 
    }
    
    public void setQuantity(Integer quantity) 
    { 
    	this.quantity = quantity; 
    }
    
    public Integer getMinStock() 
    { 
    	return minStock; 
    }
    
    public void setMinStock(Integer minStock) 
    { 
    	this.minStock = minStock; 
    }
}
