package com.packing.controller;

import com.packing.model.PackingStatus;
import com.packing.service.MarketplaceService;
import com.packing.service.PackingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/packing")
public class PackingController {

    @Autowired
    private PackingService packingService;

    @Autowired
    private MarketplaceService marketplaceService;

    @PostMapping("/confirm")
    public ResponseEntity<Map<String, Object>> confirmPacking(
            @RequestBody Map<String, String> request) {
        String clientName = request.get("clientName");
        String orderId = request.get("orderId");

        PackingStatus status = packingService.confirmPacking(clientName, orderId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", status.getStatus().equals("SUCCESS"));
        response.put("message", status.getStatus().equals("SUCCESS") 
            ? "Packing confirmed successfully" 
            : "Error confirming packing");
        response.put("status", status.getStatus());
        response.put("errorResponse", status.getErrorMessage());
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/shipping-label")
    public ResponseEntity<Map<String, Object>> generateShippingLabel(
            @RequestBody Map<String, String> request) {
        String clientName = request.get("clientName");
        String orderId = request.get("orderId");

        MarketplaceService.ShippingLabelResponse response = 
            marketplaceService.generateShippingLabel(clientName, orderId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", response.isSuccess());
        result.put("message", response.getMessage());
        result.put("shippingLabelPdf", response.getShippingLabelPdf());
        result.put("invoicePdf", response.getInvoicePdf());
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/order-info")
    public ResponseEntity<Map<String, Object>> getOrderInfo(
            @RequestBody Map<String, String> request) {
        String clientName = request.get("clientName");
        String orderId = request.get("orderId");

        MarketplaceService.OrderInfoResponse response = 
            marketplaceService.fetchOrderInfo(clientName, orderId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", response.isSuccess());
        result.put("message", response.getMessage());
        result.put("location", response.getLocation());
        result.put("itemIds", response.getItemIds());
        
        return ResponseEntity.ok(result);
    }

    @GetMapping("/status/{orderId}")
    public ResponseEntity<PackingStatus> getStatus(@PathVariable String orderId) {
        PackingStatus status = packingService.getStatusByOrderId(orderId);
        if (status != null) {
            return ResponseEntity.ok(status);
        }
        return ResponseEntity.notFound().build();
    }
}

