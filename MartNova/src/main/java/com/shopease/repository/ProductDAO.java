package com.shopease.repository;

import java.util.List;

import org.hibernate.Session;
import org.springframework.stereotype.Repository;

import com.shopease.entity.Product;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
public class ProductDAO
{

    @PersistenceContext
    private EntityManager entityManager;

    private Session session() 
    {
        return entityManager.unwrap(Session.class);
    }

    public Product save(Product product) 
    {
        session().persist(product);
        return product;
    }

    public List<Product> findAll()
    {
        return session().createQuery("SELECT p FROM Product p ORDER BY p.name", Product.class)
                .getResultList();
    }

    public Product findById(Long id) 
    {
        return session().get(Product.class, id);
    }

    public Product update(Product product)
    {
        return session().merge(product);
    }

    public void delete(Long id) 
    {
        Product product = session().get(Product.class, id);
        if (product != null) {
            session().remove(product);
        }
    }

    public List<Product> search(String name) 
    {
        return session().createQuery(
                "SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(:term) ORDER BY p.name",
                Product.class)
            .setParameter("term", "%" + name + "%")
            .getResultList();
    }

    public List<Product> lowStock() 
    {
        return session().createQuery(
                "SELECT p FROM Product p WHERE p.quantity <= p.minStock ORDER BY p.quantity, p.name",
                Product.class)
            .getResultList();
    }

    public long count() 
    {
        Long result = session().createQuery("SELECT COUNT(p) FROM Product p", Long.class)
                .getSingleResult();
        return result == null ? 0L : result;
    }

    public long countLowStock()
    {
        Long result = session().createQuery(
                "SELECT COUNT(p) FROM Product p WHERE p.quantity <= p.minStock", Long.class)
            .getSingleResult();
        return result == null ? 0L : result;
    }

    public long countSaleItemsFor(Long productId) 
    {
        Long result = session().createQuery(
                "SELECT COUNT(si) FROM SaleItem si WHERE si.product.id = :id", Long.class)
            .setParameter("id", productId)
            .getSingleResult();
        return result == null ? 0L : result;
    }
}
