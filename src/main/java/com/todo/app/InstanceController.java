package com.todo.app;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InstanceController {

    @GetMapping("/api/instance")
    public Map<String, String> instance() {
        return Map.of(
                "pod",
                System.getenv().getOrDefault("HOSTNAME", "local")
        );
    }
}