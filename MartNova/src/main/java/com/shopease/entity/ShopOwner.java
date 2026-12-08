package com.shopease.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "shop_owners")
public class ShopOwner 
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 100)
    private String passwordHash;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public ShopOwner() 
    {
    	
    }

    public ShopOwner(String username, String passwordHash, String fullName) 
    {
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() 
    {
    	return id; 
    }
    
    public String getUsername() 
    { 
    	return username; 
    }
    
    public String getPasswordHash() 
    {
    	return passwordHash; 
    }
    
    public void setPasswordHash(String passwordHash) 
    { 
    	this.passwordHash = passwordHash; 
    }
    
    public String getFullName() 
    {
    	return fullName;
    }
    
    public void setFullName(String fullName) 
    { 
    	this.fullName = fullName; 
    }
    
    public LocalDateTime getCreatedAt() 
    {
    	return createdAt;
    }
}
