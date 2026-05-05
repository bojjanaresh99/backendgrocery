package subscription_service.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import subscription_service.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}