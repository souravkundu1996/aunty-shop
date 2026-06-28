package com.auntyshop.controller;

import com.auntyshop.model.OrderRequest;
import com.auntyshop.service.SmsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final SmsService smsService;

    public OrderController(SmsService smsService) {
        this.smsService = smsService;
    }

    @PostMapping("/notify")
    public ResponseEntity<Map<String, String>> notify(@RequestBody OrderRequest order) {
        log.info("Order received - customer='{}', phone='{}', total={}",
                order.getCustomerName(), order.getCustomerPhone(), order.getTotal());

        // Build items summary for owner SMS e.g. "Cake x2, Bag x1"
        String itemsSummary = order.getItems().stream()
                .map(i -> i.getName() + " x" + i.getQty())
                .collect(Collectors.joining(", "));

        // SMS to customer
        smsService.sendOrderConfirmationToCustomer(
                order.getCustomerPhone(),
                order.getCustomerName(),
                order.getTotal()
        );

        // SMS to owner
        smsService.sendOrderDetailsToOwner(
                order.getCustomerName(),
                order.getCustomerPhone(),
                order.getAddress(),
                itemsSummary,
                order.getTotal(),
                order.getNote()
        );

        return ResponseEntity.ok(Map.of("status", "ok", "message", "Order notifications sent"));
    }
}
