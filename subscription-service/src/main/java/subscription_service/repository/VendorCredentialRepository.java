package subscription_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import subscription_service.entity.VendorCredential;

public interface VendorCredentialRepository extends JpaRepository<VendorCredential, Long> {

    Optional<VendorCredential> findByUsername(String username);
}