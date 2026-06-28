package com.auntyshop.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class SmsService {

    private static final Logger log = LoggerFactory.getLogger(SmsService.class);

    @Value("${app.sms.owner.number}")
    private String ownerNumber;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Send "Order Confirmed" SMS to customer.
     */
    public void sendOrderConfirmationToCustomer(String phone, String customerName, double total) {
        String message = "Hi " + customerName + "! Your order of Rs." + (int) total
                + " has been placed successfully at Rakhi's Collection. We will contact you shortly for delivery. Thank you!";
        send(phone, message);
    }

    /**
     * Send full order details SMS to owner.
     */
    public void sendOrderDetailsToOwner(String customerName, String customerPhone,
                                        String address, String itemsSummary, double total, String note) {
        String message = "NEW ORDER! Customer: " + customerName
                + ", Ph: " + customerPhone
                + ". Items: " + itemsSummary
                + ". Total: Rs." + (int) total
                + ". Address: " + address
                + (note != null && !note.isEmpty() ? ". Note: " + note : "");

        // Trim to 160 chars if needed (SMS limit)
        if (message.length() > 160) {
            message = message.substring(0, 157) + "...";
        }
        send(ownerNumber, message);
    }

    private void send(String phone, String message) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            // TextBelt free tier: 1 SMS/day, no signup needed
            // Use "textbelt" as key for free (1/day), or get a paid key from textbelt.com
            String body = "phone=" + phone
                    + "&message=" + java.net.URLEncoder.encode(message, java.nio.charset.StandardCharsets.UTF_8)
                    + "&key=textbelt";

            HttpEntity<String> entity = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(
                    "https://textbelt.com/text", entity, String.class);

            log.info("SMS sent to {} - status={}, response={}", phone, response.getStatusCode(), response.getBody());
        } catch (Exception e) {
            log.error("Failed to send SMS to {}: {}", phone, e.getMessage(), e);
        }
    }
}
