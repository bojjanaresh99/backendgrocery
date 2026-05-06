package com.example.order_service.controller;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.example.order_service.entity.Orders;
import com.example.order_service.enums.PaymentMethod;
import com.example.order_service.service.OrderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin("*")
public class OrderController {

    @Autowired
    private OrderService service;

    // =========================
    // ✅ PLACE ORDER
    // =========================
    @Operation(
            summary = "Place Order",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PostMapping("/place-order")
    public Orders placeOrder(

            @RequestParam(name = "cartId") Long cartId,

            @RequestParam(name = "userId") Long userId,

            @RequestParam(name = "amount") Double amount,

            @RequestParam(name = "paymentMethod")
            PaymentMethod paymentMethod,

            HttpServletRequest request) {

        Long tokenUserId =
                (Long) request.getAttribute("userId");

        if (tokenUserId == null) {
            throw new RuntimeException("Unauthorized ❌");
        }

        if (!tokenUserId.equals(userId)) {
            throw new RuntimeException("Access Denied ❌");
        }

        Orders order = new Orders();

        order.setCartId(cartId);
        order.setUserId(userId);

        order.setTotalAmount(amount);

        order.setPaymentMethod(paymentMethod);

        order.setOrderStatus("PLACED");
        order.setPaymentStatus("PAID");

        return service.createOrder(order);
    }

    // =========================
    // ✅ GET MY ORDERS
    // =========================
    @Operation(
            summary = "Get My Orders",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/my-orders")
    public List<Orders> getMyOrders(

            @RequestParam(name = "userId")
            Long userId,

            HttpServletRequest request) {

        Long tokenUserId =
                (Long) request.getAttribute("userId");

        if (tokenUserId == null) {
            throw new RuntimeException("Unauthorized ❌");
        }

        if (!tokenUserId.equals(userId)) {
            throw new RuntimeException("Access Denied ❌");
        }

        return service.getOrdersByUser(userId);
    }

    // =========================
    // ✅ GET ALL ORDERS
    // =========================
    @Operation(
            summary = "Get All Orders",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/all")
    public List<Orders> getAllOrders() {

        return service.getAllOrders();
    }

    // =========================
    // ✅ GET ORDER BY ID
    // =========================
    @Operation(
            summary = "Get Order By ID",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/{orderId}")
    public Orders getOrderById(

            @PathVariable Long orderId,

            HttpServletRequest request) {

        Long tokenUserId =
                (Long) request.getAttribute("userId");

        if (tokenUserId == null) {
            throw new RuntimeException("Unauthorized ❌");
        }

        Orders order = service.getOrderById(orderId);

        // ✅ SECURITY CHECK
        if (!order.getUserId().equals(tokenUserId)) {
            throw new RuntimeException("Access Denied ❌");
        }

        return order;
    }

 // =========================
 // ✅ UPDATE ORDER
 // =========================
 @Operation(
         summary = "Update Order",
         security = @SecurityRequirement(name = "bearerAuth")
 )
 @PutMapping("/update-order")
 public Orders updateOrder(

         @RequestParam(name = "orderId")
         Long orderId,

         @RequestParam(name = "userId")
         Long userId,

         @RequestBody Orders updatedOrder,

         HttpServletRequest request) {

     Long tokenUserId =
             (Long) request.getAttribute("userId");

     if (tokenUserId == null) {
         throw new RuntimeException("Unauthorized ❌");
     }

     // ✅ SECURITY CHECK
     if (!tokenUserId.equals(userId)) {
         throw new RuntimeException("Access Denied ❌");
     }

     Orders existingOrder =
             service.getOrderById(orderId);

     existingOrder.setCartId(updatedOrder.getCartId());

     existingOrder.setTotalAmount(
             updatedOrder.getTotalAmount());

     existingOrder.setPaymentMethod(
             updatedOrder.getPaymentMethod());

     existingOrder.setOrderStatus(
             updatedOrder.getOrderStatus());

     existingOrder.setPaymentStatus(
             updatedOrder.getPaymentStatus());

     return service.createOrder(existingOrder);
 }

//=========================
//✅ DELETE ORDER
//=========================
@Operation(
      summary = "Delete Order",
      security = @SecurityRequirement(name = "bearerAuth")
)
@DeleteMapping("/delete-order")
public String deleteOrder(

      @RequestParam(name = "orderId")
      Long orderId,

      @RequestParam(name = "userId")
      Long userId,

      HttpServletRequest request) {

  Long tokenUserId =
          (Long) request.getAttribute("userId");

  if (tokenUserId == null) {
      throw new RuntimeException("Unauthorized ❌");
  }

  // ✅ SECURITY CHECK
  if (!tokenUserId.equals(userId)) {
      throw new RuntimeException("Access Denied ❌");
  }

  Orders order =
          service.getOrderById(orderId);

  if (!order.getUserId().equals(userId)) {
      throw new RuntimeException("Access Denied ❌");
  }

  service.deleteOrder(orderId);

  return "Order Deleted Successfully ✅";
}
}