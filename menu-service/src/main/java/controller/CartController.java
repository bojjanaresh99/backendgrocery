package controller;

import entity.CartItem;
import entity.Product;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import repository.CartRepository;
import repository.ProductRepository;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin("*")
public class CartController {

    @Autowired
    private CartRepository cartRepo;

    @Autowired
    private ProductRepository productRepo;

    // ✅ ADD TO CART
    @PostMapping("/add/{userId}/{productId}")
    public CartItem addToCart(@PathVariable Long userId,
                             @PathVariable Long productId,
                             @RequestParam(defaultValue = "1") int quantity,
                             HttpServletRequest request) {

        Long tokenUserId = (Long) request.getAttribute("userId");

        if (tokenUserId == null || !tokenUserId.equals(userId)) {
            throw new RuntimeException("Access Denied ❌");
        }

        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found ❌"));

        CartItem existing = cartRepo
                .findByUserIdAndProductId(userId, productId)
                .orElse(null);

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            return cartRepo.save(existing);
        }

        CartItem item = new CartItem();
        item.setUserId(userId);
        item.setProductId(productId);
        item.setCategory(product.getCategory());
        item.setSubCategory(product.getSubCategory());
        item.setPrice(product.getPrice());
        item.setQuantity(quantity);

        return cartRepo.save(item);
    }

    // ✅ GET CART
    @GetMapping("/{userId}")
    public List<CartItem> getCart(@PathVariable Long userId,
                                 HttpServletRequest request) {

        Long tokenUserId = (Long) request.getAttribute("userId");

        if (tokenUserId == null || !tokenUserId.equals(userId)) {
            throw new RuntimeException("Access Denied ❌");
        }

        return cartRepo.findByUserId(userId);
    }

    // ✅ UPDATE CART ITEM
    @PutMapping("/{userId}/{cartId}")
    public CartItem updateCart(@PathVariable Long userId,
                              @PathVariable Long cartId,
                              @RequestParam int quantity,
                              HttpServletRequest request) {

        Long tokenUserId = (Long) request.getAttribute("userId");

        if (tokenUserId == null || !tokenUserId.equals(userId)) {
            throw new RuntimeException("Access Denied ❌");
        }

        CartItem item = cartRepo.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart item not found ❌"));

        item.setQuantity(quantity);

        return cartRepo.save(item);
    }

    // ✅ DELETE SINGLE ITEM
    @DeleteMapping("/{userId}/{cartId}")
    public String deleteItem(@PathVariable Long userId,
                            @PathVariable Long cartId,
                            HttpServletRequest request) {

        Long tokenUserId = (Long) request.getAttribute("userId");

        if (tokenUserId == null || !tokenUserId.equals(userId)) {
            throw new RuntimeException("Access Denied ❌");
        }

        CartItem item = cartRepo.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart item not found ❌"));

        cartRepo.delete(item);

        return "Item deleted ✅";
    }

    // ✅ CLEAR CART
    @DeleteMapping("/clear/{userId}")
    public String clearCart(@PathVariable Long userId,
                           HttpServletRequest request) {

        Long tokenUserId = (Long) request.getAttribute("userId");

        if (tokenUserId == null || !tokenUserId.equals(userId)) {
            throw new RuntimeException("Access Denied ❌");
        }

        cartRepo.deleteByUserId(userId);

        return "Cart cleared ✅";
    }
}