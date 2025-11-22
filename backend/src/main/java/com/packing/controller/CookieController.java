package com.packing.controller;

import com.packing.model.Cookie;
import com.packing.service.CookieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cookies")
public class CookieController {

    @Autowired
    private CookieService cookieService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> saveCookie(@RequestBody Map<String, Object> request) {
        try {
            String clientName = (String) request.get("clientName");
            if (clientName == null || clientName.isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "Client name is required");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            // Check if cookie already exists for this client
            Cookie existing = cookieService.getCookieByClientName(clientName);
            Cookie cookie;
            
            if (existing != null) {
                // Update existing cookie
                cookie = existing;
                if (request.containsKey("clientCookie")) {
                    cookie.setClientCookie((String) request.get("clientCookie"));
                }
                if (request.containsKey("databaseCookie")) {
                    cookie.setDatabaseCookie((String) request.get("databaseCookie"));
                }
            } else {
                // Create new cookie
                cookie = new Cookie();
                cookie.setClientName(clientName);
                cookie.setClientCookie((String) request.get("clientCookie"));
                cookie.setDatabaseCookie((String) request.get("databaseCookie"));
            }
            
            cookieService.saveCookie(cookie);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Cookie saved successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error saving cookie: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping
    public ResponseEntity<List<Cookie>> getAllCookies() {
        return ResponseEntity.ok(cookieService.getAllCookies());
    }

    @GetMapping("/{clientName}")
    public ResponseEntity<Cookie> getCookieByClientName(@PathVariable String clientName) {
        Cookie cookie = cookieService.getCookieByClientName(clientName);
        if (cookie != null) {
            return ResponseEntity.ok(cookie);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteCookie(@PathVariable String id) {
        try {
            Long cookieId = Long.parseLong(id);
            cookieService.deleteCookie(cookieId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Cookie deleted successfully");
            return ResponseEntity.ok(response);
        } catch (NumberFormatException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Invalid cookie ID");
            return ResponseEntity.badRequest().body(response);
        }
    }
}

