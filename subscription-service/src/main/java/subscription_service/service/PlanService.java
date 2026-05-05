package subscription_service.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import subscription_service.entity.Plan;
import subscription_service.entity.User;
import subscription_service.enums.Role;
import subscription_service.repository.PlanRepository;
import subscription_service.repository.UserRepository;

@Service
public class PlanService {

    @Autowired
    private PlanRepository repo;

    @Autowired
    private UserRepository userRepo;

    // ✅ CREATE PLAN (ONLY SUPER ADMIN)
    public Plan create(Long adminId, Plan plan) {

        // 🔍 Check admin exists
        User admin = userRepo.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found ❌"));

        // ❌ Check role
        if (!admin.getRole().equals(Role.SUPER_ADMIN)) {
            throw new RuntimeException("Only SUPER_ADMIN can create plans ❌");
        }

        // ✅ Set adminId
        plan.setCreatedBy(adminId);

        return repo.save(plan);
    }

    // ✅ GET ALL PLANS
    public List<Plan> getAll() {
        return repo.findAll();
    }
}