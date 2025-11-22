package com.packing.service;

import com.packing.model.Cookie;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class MarketplaceService {

    private static final Logger logger = LoggerFactory.getLogger(MarketplaceService.class);

    @Autowired
    private CookieService cookieService;

    public OrderInfoResponse fetchOrderInfo(String clientName, String orderId) {
        Cookie cookie = cookieService.getCookieByClientName(clientName);
        if (cookie == null) {
            return new OrderInfoResponse(false, "Cookie not found for client: " + clientName, null, null);
        }

        if (cookie.getDatabaseCookie() == null || cookie.getDatabaseCookie().isEmpty()) {
            return new OrderInfoResponse(false, "Database cookie not configured", null, null);
        }

        // MOCK DATA for testing
        try {
            // Simulate API delay
            Thread.sleep(500);
            
            // Mock order information based on order ID
            String location;
            String itemIds;
            
            if (orderId.toLowerCase().contains("test") || orderId.equals("12345")) {
                location = "Warehouse A, Section 3, Shelf 12, Bin 5";
                itemIds = "ITM-001234, ITM-005678, ITM-009012, ITM-003456";
            } else if (orderId.equals("67890")) {
                location = "Warehouse B, Section 1, Shelf 8, Bin 2";
                itemIds = "ITM-111111, ITM-222222";
            } else {
                // Default mock data
                location = "Warehouse A, Section 2, Shelf 7, Bin 3";
                itemIds = "ITM-" + orderId.substring(0, Math.min(6, orderId.length())) + "001, ITM-" + orderId.substring(0, Math.min(6, orderId.length())) + "002, ITM-" + orderId.substring(0, Math.min(6, orderId.length())) + "003";
            }
            
            logger.info("Mock: Fetched order info for order: " + orderId + " - Location: " + location);
            return new OrderInfoResponse(true, "Order information fetched successfully", 
                location, itemIds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new OrderInfoResponse(false, "Error: " + e.getMessage(), null, null);
        } catch (Exception e) {
            logger.error("Error fetching order info for order: " + orderId, e);
            String errorMsg = "Error: " + e.getMessage();
            logErrorResponse(orderId, errorMsg, "fetch-order");
            return new OrderInfoResponse(false, errorMsg, null, null);
        }
    }

    public PackingResponse confirmPacking(String clientName, String orderId) {
        Cookie cookie = cookieService.getCookieByClientName(clientName);
        if (cookie == null) {
            return new PackingResponse(false, "Cookie not found for client: " + clientName, null);
        }

        if (cookie.getClientCookie() == null || cookie.getClientCookie().isEmpty()) {
            return new PackingResponse(false, "Client cookie not configured", null);
        }

        // MOCK DATA for testing
        try {
            // Simulate API delay
            Thread.sleep(800);
            
            // Mock success/failure based on order ID
            boolean shouldSucceed = !orderId.toLowerCase().contains("fail");
            
            if (shouldSucceed) {
                logger.info("Mock: Packing confirmed for order: " + orderId + " for client: " + clientName);
                return new PackingResponse(true, "Packing confirmed successfully for order " + orderId, null);
            } else {
                String errorMsg = "Mock error: Order " + orderId + " could not be packed. Inventory insufficient.";
                logErrorResponse(orderId, errorMsg, "pack");
                return new PackingResponse(false, errorMsg, errorMsg);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new PackingResponse(false, "Error: " + e.getMessage(), e.getMessage());
        } catch (Exception e) {
            logger.error("Error confirming packing for order: " + orderId, e);
            String errorMsg = "Error: " + e.getMessage();
            logErrorResponse(orderId, errorMsg, "pack");
            return new PackingResponse(false, errorMsg, errorMsg);
        }
    }

    public ShippingLabelResponse generateShippingLabel(String clientName, String orderId) {
        Cookie cookie = cookieService.getCookieByClientName(clientName);
        if (cookie == null) {
            return new ShippingLabelResponse(false, "Cookie not found for client: " + clientName, null, null);
        }

        if (cookie.getClientCookie() == null || cookie.getClientCookie().isEmpty()) {
            return new ShippingLabelResponse(false, "Client cookie not configured", null, null);
        }

        // MOCK DATA for testing
        try {
            // Simulate API delay
            Thread.sleep(1000);
            
            // Mock success/failure based on order ID
            boolean shouldSucceed = !orderId.toLowerCase().contains("fail");
            
            if (shouldSucceed) {
                // Generate mock base64 PDF data (minimal valid PDF structure)
                String mockPdfBase64 = generateMockPdfBase64(orderId, clientName);
                
                logger.info("Mock: Shipping label generated for order: " + orderId + " for client: " + clientName);
                return new ShippingLabelResponse(true, "Shipping label and invoice generated successfully", 
                    mockPdfBase64, mockPdfBase64);
            } else {
                String errorMsg = "Mock error: Could not generate shipping label for order " + orderId;
                logErrorResponse(orderId, errorMsg, "shipping");
                return new ShippingLabelResponse(false, errorMsg, null, null);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new ShippingLabelResponse(false, "Error: " + e.getMessage(), null, null);
        } catch (Exception e) {
            logger.error("Error generating shipping label for order: " + orderId, e);
            String errorMsg = "Error: " + e.getMessage();
            logErrorResponse(orderId, errorMsg, "shipping");
            return new ShippingLabelResponse(false, errorMsg, null, null);
        }
    }
    
    private String generateMockPdfBase64(String orderId, String clientName) {
        // Generate a minimal valid PDF structure as base64
        // This is a very simple PDF that will be recognized as a PDF file
        String pdfContent = "%PDF-1.4\n" +
            "1 0 obj\n" +
            "<< /Type /Catalog /Pages 2 0 R >>\n" +
            "endobj\n" +
            "2 0 obj\n" +
            "<< /Type /Pages /Kids [3 0 R] /Count 1 >>\n" +
            "endobj\n" +
            "3 0 obj\n" +
            "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Contents 4 0 R >>\n" +
            "endobj\n" +
            "4 0 obj\n" +
            "<< /Length 100 >>\n" +
            "stream\n" +
            "BT /F1 12 Tf 100 700 Td (Shipping Label for Order: " + orderId + ") Tj ET\n" +
            "BT /F1 12 Tf 100 680 Td (Client: " + clientName + ") Tj ET\n" +
            "endstream\n" +
            "endobj\n" +
            "xref\n" +
            "0 5\n" +
            "trailer\n" +
            "<< /Size 5 /Root 1 0 R >>\n" +
            "startxref\n" +
            "500\n" +
            "%%EOF";
        
        return java.util.Base64.getEncoder().encodeToString(pdfContent.getBytes(StandardCharsets.UTF_8));
    }

    private void logErrorResponse(String orderId, String errorResponse, String action) {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            String filename = String.format("error_%s_%s_%s.txt", action, orderId, timestamp);
            String filepath = "logs/" + filename;
            
            java.io.File logDir = new java.io.File("logs");
            if (!logDir.exists()) {
                logDir.mkdirs();
            }
            
            FileWriter writer = new FileWriter(filepath);
            writer.write("Order ID: " + orderId + "\n");
            writer.write("Action: " + action + "\n");
            writer.write("Timestamp: " + timestamp + "\n");
            writer.write("Error Response:\n" + errorResponse);
            writer.close();
            
            logger.info("Error logged to: " + filepath);
        } catch (IOException e) {
            logger.error("Failed to log error response", e);
        }
    }

    public static class PackingResponse {
        private boolean success;
        private String message;
        private String errorResponse;

        public PackingResponse(boolean success, String message, String errorResponse) {
            this.success = success;
            this.message = message;
            this.errorResponse = errorResponse;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public String getErrorResponse() {
            return errorResponse;
        }
    }

    public static class ShippingLabelResponse {
        private boolean success;
        private String message;
        private String shippingLabelPdf;
        private String invoicePdf;

        public ShippingLabelResponse(boolean success, String message, String shippingLabelPdf, String invoicePdf) {
            this.success = success;
            this.message = message;
            this.shippingLabelPdf = shippingLabelPdf;
            this.invoicePdf = invoicePdf;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public String getShippingLabelPdf() {
            return shippingLabelPdf;
        }

        public String getInvoicePdf() {
            return invoicePdf;
        }
    }

    public static class OrderInfoResponse {
        private boolean success;
        private String message;
        private String location;
        private String itemIds;

        public OrderInfoResponse(boolean success, String message, String location, String itemIds) {
            this.success = success;
            this.message = message;
            this.location = location;
            this.itemIds = itemIds;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public String getLocation() {
            return location;
        }

        public String getItemIds() {
            return itemIds;
        }
    }
}

