package subscription_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import subscription_service.entity.Subscription;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    Subscription findTopByUserIdOrderByIdDesc(Long userId);
}