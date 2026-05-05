package subscription_service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL) // ✅ hide null fields
public class AuthResponse {

    private String token;
    private String role;

    private Long userId;
    private Long vendorId;
    private Long adminId;

    private String email;
    private String name;
    private String mobile;
    private boolean isSubscribed;

    public AuthResponse(String token, String role,
                        Long userId, Long vendorId, Long adminId,
                        String email, String name, String mobile,
                        boolean isSubscribed) {

        this.token = token;
        this.role = role;

        this.userId = userId;
        this.vendorId = vendorId;
        this.adminId = adminId;

        this.email = email;
        this.name = name;
        this.mobile = mobile;
        this.isSubscribed = isSubscribed;
    }

    public String getToken() { return token; }
    public String getRole() { return role; }

    public Long getUserId() { return userId; }
    public Long getVendorId() { return vendorId; }
    public Long getAdminId() { return adminId; }

    public String getEmail() { return email; }
    public String getName() { return name; }
    public String getMobile() { return mobile; }
    public boolean isSubscribed() { return isSubscribed; }
}