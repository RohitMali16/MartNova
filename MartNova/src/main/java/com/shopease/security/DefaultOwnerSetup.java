package com.shopease.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DefaultOwnerSetup implements ApplicationRunner 
{
    private static final Logger log = LoggerFactory.getLogger(DefaultOwnerSetup.class);

    private final ShopOwnerService ownerService;

    @Value("${shopease.owner.username:admin}")
    private String username;

    @Value("${shopease.owner.password:admin123}")
    private String password;

    @Value("${shopease.owner.full-name:Shop Owner}")
    private String fullName;

    public DefaultOwnerSetup(ShopOwnerService ownerService)
    {
        this.ownerService = ownerService;
    }

    @Override
    public void run(ApplicationArguments args) 
    {
        if (ownerService.createOwnerIfNoneExists(username, password, fullName)) 
        {
            log.info("Created shop owner account '{}'. Log in at http://localhost:8080", username);
        }
    }
}
