package subscription_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import subscription_service.entity.Subscription;
import subscription_service.service.SubscriptionService;

@RestController
@RequestMapping("/api/subscriptions")
@CrossOrigin(origins = "*")
public class SubscriptionController {

    @Autowired
    private SubscriptionService service;

    // ✅ FIXED METHOD
    @PostMapping("/create")
    public Subscription create(
            @RequestParam Long userId,
            @RequestParam Long planId) {

        return service.create(userId, planId);
    }

    @GetMapping("/all")
    public List<Subscription> getAll() {
        return service.getAll();
    }
}