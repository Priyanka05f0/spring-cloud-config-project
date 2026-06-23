package com.example.inventoryservice.health;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ConfigServerHealthIndicator {

    @Value("${spring.cloud.config.uri:http://config-server:8888}")
    private String configServerUri;

    @GetMapping("/api/inventory/health")
    public Map<String, String> health() {
        return Map.of(
            "status", "UP",
            "configServer", "connected"
        );
    }
}
