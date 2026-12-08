package com.shopease.controller;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopease.service.ProductService;
import com.shopease.service.SaleService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController 
{
    private final ProductService products;
    private final SaleService sales;

    public DashboardController(ProductService products, SaleService sales) 
    {
        this.products = products;
        this.sales = sales;
    }

    @GetMapping
    public Map<String, Object> summary() 
    {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalProducts", products.count());
        result.put("todaySales", sales.todayTotal());
        result.put("lowStockItems", products.countLowStock());
        result.put("totalSalesCount", sales.count());
        return result;
    }
}
