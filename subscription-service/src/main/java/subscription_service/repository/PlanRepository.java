package subscription_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import subscription_service.entity.Plan;

public interface PlanRepository extends JpaRepository<Plan, Long> {}