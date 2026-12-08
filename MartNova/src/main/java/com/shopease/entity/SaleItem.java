package com.shopease.entity;

import java.math.BigDecimal;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "sale_items")
public class SaleItem 
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal lineTotal;

    public SaleItem() 
    {
    	
    }

    public SaleItem(Product product, Integer quantity, BigDecimal unitPrice, BigDecimal lineTotal) 
    {
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
    }

    public Long getId() 
    { 
    	return id; 
    }
    
    @JsonIgnore
    public Sale getSale() 
    { 
    	return sale;
    }
    
    public void setSale(Sale sale) 
    { 
    	this.sale = sale; 
    }
    
    public Product getProduct() 
    { 
    	return product; 
    }
    
    public Integer getQuantity() 
    { 
    	return quantity; 
    }
    
    public BigDecimal getUnitPrice() 
    { 
    	return unitPrice; 
    }
    
    public BigDecimal getLineTotal() 
    { 
    	return lineTotal; 
    }
}
