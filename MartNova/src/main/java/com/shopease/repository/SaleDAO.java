package com.shopease.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.hibernate.Session;
import org.springframework.stereotype.Repository;

import com.shopease.entity.Sale;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
public class SaleDAO
{

    @PersistenceContext
    private EntityManager entityManager;

    private Session session() 
    {
        return entityManager.unwrap(Session.class);
    }

    public Sale save(Sale sale) 
    {
        session().persist(sale);   
        return sale;
    }

    public List<Sale> findAll() 
    {
        return session().createQuery(
                "SELECT DISTINCT s FROM Sale s LEFT JOIN FETCH s.items ORDER BY s.createdAt DESC, s.id DESC",
                Sale.class)
            .getResultList();
    }

    public BigDecimal todayTotal() 
    {
        BigDecimal total = session().createQuery(
                "SELECT SUM(s.total) FROM Sale s WHERE s.createdAt >= :start AND s.createdAt < :end",
                BigDecimal.class)
            .setParameter("start", LocalDate.now().atStartOfDay())
            .setParameter("end", LocalDate.now().plusDays(1).atStartOfDay())
            .getSingleResult();
        return total == null ? BigDecimal.ZERO : total;
    }

    public long count() 
    {
        Long result = session().createQuery("SELECT COUNT(s) FROM Sale s", Long.class)
                .getSingleResult();
        return result == null ? 0L : result;
    }
}
