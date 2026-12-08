package com.shopease.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopease.entity.ShopOwner;
import com.shopease.repository.ShopOwnerDAO;

@Service
public class ShopOwnerService implements UserDetailsService 
{
    private final ShopOwnerDAO ownerDAO;
    private final PasswordEncoder passwordEncoder;

    public ShopOwnerService(ShopOwnerDAO ownerDAO, PasswordEncoder passwordEncoder) 
    {
        this.ownerDAO = ownerDAO;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) 
    {
        ShopOwner owner = ownerDAO.findByUsername(username.trim())
            .orElseThrow(() -> new UsernameNotFoundException("No owner called " + username));

        return User.withUsername(owner.getUsername())
            .password(owner.getPasswordHash())
            .roles("OWNER")
            .build();
    }

    @Transactional(readOnly = true)
    public ShopOwner findOwner(String username) 
    {
        return ownerDAO.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("Owner not found: " + username));
    }
    @Transactional
    public boolean createOwnerIfNoneExists(String username, String rawPassword, String fullName) 
    {
        if (ownerDAO.count() > 0) 
        {
            return false;
        }
        String hash = passwordEncoder.encode(rawPassword);
        ownerDAO.save(new ShopOwner(username.trim(), hash, fullName.trim()));
        return true;
    }
}
