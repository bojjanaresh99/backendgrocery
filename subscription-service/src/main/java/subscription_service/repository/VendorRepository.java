package subscription_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import subscription_service.entity.Vendor;

public interface VendorRepository extends JpaRepository<Vendor, Long> {
}