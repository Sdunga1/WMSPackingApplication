package com.packing.dao;

import com.packing.model.PackingStatus;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PackingStatusDao {

    @Autowired
    private SessionFactory sessionFactory;

    public void save(PackingStatus status) {
        Session session = sessionFactory.getCurrentSession();
        session.save(status);
    }

    public PackingStatus findByOrderId(String orderId) {
        Session session = sessionFactory.getCurrentSession();
        Query<PackingStatus> query = session.createQuery("FROM PackingStatus WHERE orderId = :orderId ORDER BY createdAt DESC", PackingStatus.class);
        query.setParameter("orderId", orderId);
        query.setMaxResults(1);
        return query.uniqueResult();
    }

    public List<PackingStatus> findAll() {
        Session session = sessionFactory.getCurrentSession();
        return session.createQuery("FROM PackingStatus ORDER BY createdAt DESC", PackingStatus.class).list();
    }
}

