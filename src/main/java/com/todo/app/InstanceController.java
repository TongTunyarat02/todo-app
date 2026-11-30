package com.todo.app;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InstanceController {

    private static final Logger log = LoggerFactory.getLogger(InstanceController.class);

    @GetMapping("/api/instance")
    public Map<String, String> instance() {
        log.info("Pod: {}", System.getenv().getOrDefault("HOSTNAME", "local"));
        return Map.of(
                "pod",
                System.getenv().getOrDefault("HOSTNAME", "local")
        );
    }
}