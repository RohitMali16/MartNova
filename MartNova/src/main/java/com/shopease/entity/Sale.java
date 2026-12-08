package com.shopease.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "sales")
public class Sale 
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SaleItem> items = new ArrayList<>();

    public Sale() 
    {
    	
    }

    public Sale(BigDecimal total, LocalDateTime createdAt) 
    {
        this.total = total;
        this.createdAt = createdAt;
    }

    public void addItem(SaleItem item)
    {
        items.add(item);
        item.setSale(this);
    }

    public Long getId() 
    { 
    	return id; 
    }
    
    public BigDecimal getTotal() 
    { 
    	return total; 
    }
    
    public void setTotal(BigDecimal total) 
    { 
    	this.total = total; 
    }
    
    public LocalDateTime getCreatedAt() 
    { 
    	return createdAt; 
    }
    
    public void setCreatedAt(LocalDateTime createdAt) 
    {
    	this.createdAt = createdAt; 
    }
    
    public List<SaleItem> getItems() 
    { 
    	return items; 
    }
}
