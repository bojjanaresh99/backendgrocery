package subscription_service.service;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import subscription_service.config.JwtUtil;
import subscription_service.dto.*;
import subscription_service.entity.*;
import subscription_service.enums.Role;
import subscription_service.repository.*;

@Service
public class AuthService {

    @Autowired private UserRepository userRepo;
    @Autowired private SubscriptionRepository subRepo;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;

    @Autowired private VendorCredentialRepository credentialRepo;
    @Autowired private VendorRepository vendorRepo;

    // =========================
    // USER REGISTER
    // =========================
    public String register(RegisterRequest req) {

        if (userRepo.findByEmail(req.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists ❌");
        }

        User user = new User();
        user.setName(req.getName());
        user.setMobile(req.getMobile());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(req.getRole());

        userRepo.save(user);

        return "User Registered Successfully ✅";
    }

    // =========================
    // USER / ADMIN LOGIN
    // =========================
    public AuthResponse login(LoginRequest req) {

        User user = userRepo.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found ❌"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password ❌");
        }

        // ✅ USER TOKEN
        String token = jwtUtil.generateUserToken(user.getId());
     // 🔥 DEBUG HERE
        System.out.println("LOGIN USER ID: " + user.getId());
        System.out.println("GENERATED TOKEN: " + token);
        
        Subscription sub = subRepo.findTopByUserIdOrderByIdDesc(user.getId());

        boolean isSubscribed = sub != null &&
                sub.getExpiryDate() != null &&
                sub.getExpiryDate().isAfter(LocalDate.now());

        // =========================
        // SUPER ADMIN
        // =========================
        if (user.getRole() == Role.SUPER_ADMIN) {

            return new AuthResponse(
                    token,
                    "SUPER_ADMIN",
                    null,
                    null,
                    user.getId(),   // adminId
                    user.getEmail(),
                    user.getName(),
                    user.getMobile(),
                    true
            );
        }

        // =========================
        // USER LOGIN RESPONSE
        // =========================
        return new AuthResponse(
                token,
                user.getRole().name(),
                user.getId(),   // userId
                null,
                null,
                user.getEmail(),
                user.getName(),
                user.getMobile(),
                isSubscribed
        );
    }

    // =========================
    // VENDOR LOGIN
    // =========================
    public AuthResponse vendorLogin(LoginRequest req) {

        VendorCredential credential = credentialRepo
                .findByUsername(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Vendor not found ❌"));

        // ⚠️ FIX: use encoder instead of plain check
        // (IMPORTANT for production)
        if (!req.getPassword().equals(credential.getPassword())) {
            throw new RuntimeException("Invalid password ❌");
        }

        Vendor vendor = vendorRepo.findById(credential.getVendorId())
                .orElseThrow(() -> new RuntimeException("Vendor not found ❌"));

        // ✅ VENDOR TOKEN
        String token = jwtUtil.generateVendorToken(vendor.getId());

        return new AuthResponse(
                token,
                "VENDOR",
                null,
                vendor.getId(),   // vendorId
                null,
                vendor.getEmail(),
                vendor.getName(),
                vendor.getMobile(),
                true
        );
    }
}