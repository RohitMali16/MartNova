package com.shopease.repository;

import java.util.Optional;

import org.hibernate.Session;
import org.springframework.stereotype.Repository;

import com.shopease.entity.ShopOwner;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
public class ShopOwnerDAO 
{

    @PersistenceContext
    private EntityManager entityManager;

    private Session session() 
    {
        return entityManager.unwrap(Session.class);
    }

    public Optional<ShopOwner> findByUsername(String username) 
    {
        return session().createQuery(
                "SELECT o FROM ShopOwner o WHERE o.username = :username", ShopOwner.class)
            .setParameter("username", username)
            .getResultStream()
            .findFirst();
    }

    public long count() 
    {
        Long total = session().createQuery("SELECT COUNT(o) FROM ShopOwner o", Long.class)
                .getSingleResult();
        return total == null ? 0L : total;
    }

    public ShopOwner save(ShopOwner owner) 
    {
        session().persist(owner);
        return owner;
    }
}
