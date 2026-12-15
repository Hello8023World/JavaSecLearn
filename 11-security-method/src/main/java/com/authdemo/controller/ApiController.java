package com.authdemo.controller;

import com.authdemo.service.ProtectedService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final ProtectedService service;
    public ApiController(ProtectedService service) { this.service = service; }

    @GetMapping("/profile")
    public Map<String, Object> profile() {
        return Map.of("success", true, "method", "Spring Security @PreAuthorize + SpEL");
    }
    @GetMapping("/system") public Map<String, Object> system() { return service.system(); }
    @GetMapping("/audit") public Map<String, Object> audit() { return service.audit(); }
    @GetMapping("/self") public Map<String, Object> self(@RequestParam String username) { return service.selfOrAdmin(username); }
}
