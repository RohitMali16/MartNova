package com.shopease.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.shopease.entity.Sale;
import com.shopease.service.SaleService;

@RestController
@RequestMapping("/api/sales")
public class SaleController 
{
    private final SaleService service;

    public SaleController(SaleService service) 
    {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Sale create(@RequestBody Map<String, List<Map<String, Object>>> body) 
    {
        return service.createSale(body.get("items"));
    }

    @GetMapping
    public List<Sale> all()
    { 
    	return service.all(); 
    }
}
