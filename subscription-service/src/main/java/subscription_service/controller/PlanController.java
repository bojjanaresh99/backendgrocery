package subscription_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import subscription_service.entity.Plan;
import subscription_service.service.PlanService;

@RestController
@RequestMapping("/api/plans")
@CrossOrigin("*")
public class PlanController {

    @Autowired
    private PlanService service;

    // ✅ CREATE PLAN WITH ADMIN ID
    @PostMapping("/create")
    public Plan createPlan(
            @RequestParam Long adminId,
            @RequestBody Plan plan) {

        return service.create(adminId, plan);
    }

    @GetMapping("/all")
    public List<Plan> getAll() {
        return service.getAll();
    }
}