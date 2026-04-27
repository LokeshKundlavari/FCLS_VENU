
package com.example.demo;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/greet")
public class GreetingController {

    private final GreetingService service;

    public GreetingController(GreetingService service) {
        this.service = service;
    }

    @GetMapping
    public String get(@RequestParam String name) {
        return service.getGreeting(name);
    }

    @PutMapping
    public String update(@RequestParam String name) {
        return service.updateGreeting(name);
    }

    @DeleteMapping
    public void evict(@RequestParam String name) {
        service.evictGreeting(name);
    }

    @DeleteMapping("/all")
    public void evictAll() {
        service.evictAllGreetings();
    }
}