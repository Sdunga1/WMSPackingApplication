package com.packing.model;

import javax.persistence.*;

@Entity
@Table(name = "cookies")
public class Cookie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_name", nullable = false, unique = true)
    private String clientName;

    @Column(name = "client_cookie", columnDefinition = "TEXT")
    private String clientCookie;

    @Column(name = "database_cookie", columnDefinition = "TEXT")
    private String databaseCookie;

    public Cookie() {}

    public Cookie(String clientName, String clientCookie, String databaseCookie) {
        this.clientName = clientName;
        this.clientCookie = clientCookie;
        this.databaseCookie = databaseCookie;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getClientCookie() {
        return clientCookie;
    }

    public void setClientCookie(String clientCookie) {
        this.clientCookie = clientCookie;
    }

    public String getDatabaseCookie() {
        return databaseCookie;
    }

    public void setDatabaseCookie(String databaseCookie) {
        this.databaseCookie = databaseCookie;
    }
}

