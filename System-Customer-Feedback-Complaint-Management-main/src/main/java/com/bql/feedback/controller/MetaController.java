package com.bql.feedback.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/meta")
public class MetaController {

    @GetMapping
    public ResponseEntity<Map<String, Object>> getMeta() {
        List<Map<String, String>> departments = List.of(
                Map.of("id", "TECHNICAL", "name", "Kỹ thuật"),
                Map.of("id", "CLEANING", "name", "Vệ sinh"),
                Map.of("id", "SECURITY", "name", "An ninh"),
                Map.of("id", "ACCOUNTING", "name", "Kế toán"),
                Map.of("id", "CUSTOMER_SERVICE", "name", "Chăm sóc khách hàng")
        );
        return ResponseEntity.ok(Map.of("departments", departments));
    }
}
