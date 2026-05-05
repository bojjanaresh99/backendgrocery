package subscription_service.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import subscription_service.entity.Plan;
import subscription_service.entity.Subscription;
import subscription_service.enums.PlanType;
import subscription_service.repository.PlanRepository;
import subscription_service.repository.SubscriptionRepository;

@Service
public class SubscriptionService {

    @Autowired
    private SubscriptionRepository repo;

    @Autowired
    private PlanRepository planRepo;

    // ✅ CREATE SUBSCRIPTION (IMPROVED)
    public Subscription create(Long userId, Long planId) {

        // 🔍 Validate inputs
        if (userId == null || planId == null) {
            throw new RuntimeException("UserId or PlanId is missing ❌");
        }

        // 🔍 Fetch Plan
        Plan plan = planRepo.findById(planId)
                .orElseThrow(() -> new RuntimeException("Plan not found ❌"));

        if (plan.getPlanType() == null) {
            throw new RuntimeException("PlanType is NULL ❌");
        }

        // 🔍 Check existing active subscription
        Subscription existing = repo.findTopByUserIdOrderByIdDesc(userId);

        if (existing != null &&
                existing.getExpiryDate() != null &&
                existing.getExpiryDate().isAfter(LocalDate.now())) {

            throw new RuntimeException("User already has active subscription ❌");
        }

        // 🧱 Create Subscription
        Subscription sub = new Subscription();
        sub.setUserId(userId);
        sub.setPlan(plan);
        sub.setStartDate(LocalDate.now());

        // ✅ EXPIRY LOGIC (CLEAN)
        switch (plan.getPlanType()) {
            case MONTHLY:
                sub.setExpiryDate(LocalDate.now().plusMonths(1));
                break;

            case YEARLY:
                sub.setExpiryDate(LocalDate.now().plusYears(1));
                break;

            default:
                throw new RuntimeException("Invalid PlanType ❌");
        }

        sub.setStatus("ACTIVE");

        // 💾 Save
        return repo.save(sub);
    }

    // ✅ GET ALL SUBSCRIPTIONS
    public List<Subscription> getAll() {
        return repo.findAll();
    }

    // ✅ GET USER SUBSCRIPTION (LATEST)
    public Subscription getUserSubscription(Long userId) {
        return repo.findTopByUserIdOrderByIdDesc(userId);
    }

    // ✅ CHECK SUBSCRIPTION STATUS (VERY USEFUL FOR LOGIN)
    public boolean isUserSubscribed(Long userId) {

        Subscription sub = repo.findTopByUserIdOrderByIdDesc(userId);

        return sub != null &&
                sub.getExpiryDate() != null &&
                sub.getExpiryDate().isAfter(LocalDate.now());
    }
}