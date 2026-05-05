package repository;

import entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByVendorId(Long vendorId);

    List<Product> findByParentIdAndVendorId(Long parentId, Long vendorId);

    // ✅ ADD THIS (IMPORTANT)
    Optional<Product> findByIdAndVendorId(Long id, Long vendorId);
}