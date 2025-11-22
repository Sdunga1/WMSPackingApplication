package com.packing.dao;

import com.packing.model.Cookie;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CookieDao {

    @Autowired
    private SessionFactory sessionFactory;

    public void save(Cookie cookie) {
        Session session = sessionFactory.getCurrentSession();
        session.saveOrUpdate(cookie);
    }

    public Cookie findByClientName(String clientName) {
        Session session = sessionFactory.getCurrentSession();
        Query<Cookie> query = session.createQuery("FROM Cookie WHERE clientName = :clientName", Cookie.class);
        query.setParameter("clientName", clientName);
        return query.uniqueResult();
    }

    public List<Cookie> findAll() {
        Session session = sessionFactory.getCurrentSession();
        return session.createQuery("FROM Cookie", Cookie.class).list();
    }

    public void delete(Long id) {
        Session session = sessionFactory.getCurrentSession();
        Cookie cookie = session.get(Cookie.class, id);
        if (cookie != null) {
            session.delete(cookie);
        }
    }
}

