package com.packing.service;

import com.packing.dao.CookieDao;
import com.packing.model.Cookie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CookieService {

    @Autowired
    private CookieDao cookieDao;

    public void saveCookie(Cookie cookie) {
        cookieDao.save(cookie);
    }

    public Cookie getCookieByClientName(String clientName) {
        return cookieDao.findByClientName(clientName);
    }

    public List<Cookie> getAllCookies() {
        return cookieDao.findAll();
    }

    public void deleteCookie(Long id) {
        cookieDao.delete(id);
    }
}

