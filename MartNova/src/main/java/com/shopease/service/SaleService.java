package com.shopease.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopease.entity.Product;
import com.shopease.entity.Sale;
import com.shopease.entity.SaleItem;
import com.shopease.repository.ProductDAO;
import com.shopease.repository.SaleDAO;

@Service
public class SaleService 
{
    private final SaleDAO saleDAO;
    private final ProductDAO productDAO;

    public SaleService(SaleDAO saleDAO, ProductDAO productDAO) 
    {
        this.saleDAO = saleDAO;
        this.productDAO = productDAO;
    }

    @Transactional
    public Sale createSale(List<Map<String, Object>> requestedItems) 
    {
        if (requestedItems == null || requestedItems.isEmpty()) {
            throw new IllegalArgumentException("Add at least one product to the bill");
        }

        Sale sale = new Sale(BigDecimal.ZERO, LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        BigDecimal total = BigDecimal.ZERO;

        for (Map<String, Object> row : requestedItems) 
        {
            if (row == null || row.get("productId") == null || row.get("quantity") == null) 
            {
                throw new IllegalArgumentException("Each bill item needs a productId and a quantity");
            }
            
            Long productId = Long.valueOf(row.get("productId").toString());
            int quantity = (int) Double.parseDouble(row.get("quantity").toString());

            if (quantity <= 0) throw new IllegalArgumentException("Quantity must be at least 1");

            Product product = productDAO.findById(productId);
            if (product == null) throw new IllegalArgumentException("Product not found: " + productId);
            
            if (product.getQuantity() < quantity) 
            {
                throw new IllegalArgumentException("Not enough stock for " + product.getName()
                    + " (available: " + product.getQuantity() + ")");
            }

            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
            total = total.add(lineTotal);

            product.setQuantity(product.getQuantity() - quantity);

            sale.addItem(new SaleItem(product, quantity, product.getPrice(), lineTotal));
        }

        sale.setTotal(total);
        return saleDAO.save(sale);
    }

    @Transactional(readOnly = true)
    public List<Sale> all() 
    {
    	return saleDAO.findAll(); 
    }

    @Transactional(readOnly = true)
    public BigDecimal todayTotal() 
    {
    	return saleDAO.todayTotal(); 
    }

    @Transactional(readOnly = true)
    public long count() 
    {
    	return saleDAO.count(); 
    }
}
