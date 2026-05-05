package controller;

import entity.Product;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import repository.ProductRepository;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductRepository repository;

    // ✅ CREATE PRODUCT
    @PostMapping
    public Product createProduct(@RequestBody Product product, HttpServletRequest request) {

        Long vendorId = (Long) request.getAttribute("vendorId");

        if (vendorId == null) {
            throw new RuntimeException("Unauthorized ❌");
        }

        product.setVendorId(vendorId);

        return repository.save(product);
    }

    // ✅ GET ALL PRODUCTS (ONLY THIS VENDOR - TOKEN BASED)
    @GetMapping
    public List<Product> getProducts(HttpServletRequest request) {

        Long vendorId = (Long) request.getAttribute("vendorId");

        if (vendorId == null) {
            throw new RuntimeException("Unauthorized ❌");
        }

        return repository.findByVendorId(vendorId);
    }

 // ✅ SECURE: GET PRODUCTS BY VENDOR ID (TOKEN REQUIRED)
    @GetMapping("/vendor/{vendorId}")
    public List<Product> getProductsByVendorId(@PathVariable Long vendorId,
                                               HttpServletRequest request) {

        Long tokenVendorId = (Long) request.getAttribute("vendorId");

        if (tokenVendorId == null) {
            throw new RuntimeException("Unauthorized ❌");
        }

        // 🔐 Ensure user can only access their own data
        if (!tokenVendorId.equals(vendorId)) {
            throw new RuntimeException("Access Denied ❌");
        }

        return repository.findByVendorId(tokenVendorId);
    }

    // ✅ GET PRODUCTS BY PARENT ID
    @GetMapping("/parent/{parentId}")
    public List<Product> getByParentId(@PathVariable Long parentId,
                                       HttpServletRequest request) {

        Long vendorId = (Long) request.getAttribute("vendorId");

        if (vendorId == null) {
            throw new RuntimeException("Unauthorized ❌");
        }

        return repository.findByParentIdAndVendorId(parentId, vendorId);
    }
    
 // ✅ UPDATE PRODUCT (ONLY OWNER CAN UPDATE)
    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable Long id,
                                 @RequestBody Product updatedProduct,
                                 HttpServletRequest request) {

        Long vendorId = (Long) request.getAttribute("vendorId");

        if (vendorId == null) {
            throw new RuntimeException("Unauthorized ❌");
        }

        // 🔍 Fetch product only if it belongs to this vendor
        Product product = repository.findByIdAndVendorId(id, vendorId)
                .orElseThrow(() -> new RuntimeException("Product not found or access denied ❌"));

        // ✏️ Update fields
        product.setCategory(updatedProduct.getCategory());
        product.setSubCategory(updatedProduct.getSubCategory());
        product.setPrice(updatedProduct.getPrice());
        product.setStock(updatedProduct.getStock());

        // ⚠️ Do NOT allow vendorId change
        // ⚠️ parentId optional update (only if you want)
        product.setParentId(updatedProduct.getParentId());

        return repository.save(product);
    }
    
 // ✅ DELETE PRODUCT (ONLY OWNER CAN DELETE)
    @DeleteMapping("/{id}")
    public String deleteProduct(@PathVariable Long id,
                               HttpServletRequest request) {

        Long vendorId = (Long) request.getAttribute("vendorId");

        if (vendorId == null) {
            throw new RuntimeException("Unauthorized ❌");
        }

        Product product = repository.findByIdAndVendorId(id, vendorId)
                .orElseThrow(() -> new RuntimeException("Product not found or access denied ❌"));

        repository.delete(product);

        return "Product deleted successfully ✅";
    }

 
}