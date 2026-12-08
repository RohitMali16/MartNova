package com.shopease.controller;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopease.entity.ShopOwner;
import com.shopease.security.ShopOwnerService;

@RestController
@RequestMapping("/api/auth")
public class AuthController 
{
    private final ShopOwnerService ownerService;

    public AuthController(ShopOwnerService ownerService) 
    {
        this.ownerService = ownerService;
    }

    @GetMapping("/me")
    public Map<String, String> currentOwner(Principal principal) 
    {
        ShopOwner owner = ownerService.findOwner(principal.getName());

        Map<String, String> result = new LinkedHashMap<>();
        result.put("username", owner.getUsername());
        result.put("fullName", owner.getFullName());
        return result;
    }
}
