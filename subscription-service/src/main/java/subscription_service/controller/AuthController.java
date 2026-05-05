package subscription_service.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import subscription_service.dto.*;
import subscription_service.enums.Role;
import subscription_service.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin("*")
public class AuthController {

    @Autowired
    private AuthService service;

    @PostMapping("/register/super-admin")
    public String registerAdmin(@RequestBody RegisterRequest req) {
        req.setRole(Role.SUPER_ADMIN);
        return service.register(req);
    }

    @PostMapping("/register/user")
    public String registerUser(@RequestBody RegisterRequest req) {
        req.setRole(Role.USER);
        return service.register(req);
    }

    @PostMapping("/register/vendor")
    public String registerVendor(@RequestBody RegisterRequest req) {
        req.setRole(Role.VENDOR);
        return service.register(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest req) {
        return service.login(req);
    }

    // ✅ NEW VENDOR LOGIN API
    @PostMapping("/vendor-login")
    public AuthResponse vendorLogin(@RequestBody LoginRequest req) {
        return service.vendorLogin(req);
    }
}