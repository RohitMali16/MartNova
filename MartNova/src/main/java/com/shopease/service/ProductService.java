package com.shopease.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopease.entity.Product;
import com.shopease.repository.ProductDAO;

@Service
public class ProductService 
{
    private final ProductDAO productDAO;

    public ProductService(ProductDAO productDAO) 
    {
        this.productDAO = productDAO;
    }

    @Transactional
    public Product add(Product product) 
    {
        product.setId(null);
        return productDAO.save(product);
    }

    @Transactional(readOnly = true)
    public List<Product> all() 
    { 
    	return productDAO.findAll(); 
    }

    @Transactional(readOnly = true)
    public Product byId(Long id) 
    {
        Product product = productDAO.findById(id);
        if (product == null) throw new IllegalArgumentException("Product not found: " + id);
        return product;
    }

    @Transactional
    public Product update(Long id, Product input) 
    {
        Product existing = byId(id);   
        existing.setName(input.getName());
        existing.setCategory(input.getCategory());
        existing.setPrice(input.getPrice());
        existing.setQuantity(input.getQuantity());
        existing.setMinStock(input.getMinStock());
        return productDAO.update(existing);
    }

    @Transactional
    public void delete(Long id) 
    {
        Product product = byId(id);
        long usedInSales = productDAO.countSaleItemsFor(id);
        if (usedInSales > 0) 
        {
            throw new IllegalArgumentException("Cannot delete \"" + product.getName()
                + "\" because it appears in " + usedInSales
                + " sale record(s). Set its quantity to 0 instead.");
        }
        productDAO.delete(id);
    }

    @Transactional(readOnly = true)
    public List<Product> search(String name) 
    {
        return productDAO.search(name == null ? "" : name.trim());
    }

    @Transactional(readOnly = true)
    public List<Product> lowStock() 
    {
    	return productDAO.lowStock(); 
    }

    @Transactional(readOnly = true)
    public long count() 
    {
    	return productDAO.count(); 
    }

    @Transactional(readOnly = true)
    public long countLowStock() 
    {
    	return productDAO.countLowStock();
    }
}
