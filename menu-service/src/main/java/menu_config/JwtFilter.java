package menu_config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtFilter implements Filter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String authHeader = req.getHeader("Authorization");

        System.out.println("Authorization Header: " + authHeader);

        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            String token = authHeader.substring(7);

            // ✅ EMPTY TOKEN CHECK
            if (token.trim().isEmpty()) {
                res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token missing ❌");
                return;
            }

            try {

                Long userId = jwtUtil.extractUserId(token);
                Long vendorId = jwtUtil.extractVendorId(token);

                System.out.println("Extracted userId: " + userId);
                System.out.println("Extracted vendorId: " + vendorId);

                if (userId != null) {
                    req.setAttribute("userId", userId);
                }

                if (vendorId != null) {
                    req.setAttribute("vendorId", vendorId);
                }

                // ❌ INVALID TOKEN
                if (userId == null && vendorId == null) {
                    res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid Token ❌");
                    return;
                }

            } catch (Exception e) {
                e.printStackTrace();
                res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid Token ❌");
                return;
            }
        } else {
            System.out.println("No Authorization header found");
        }

        chain.doFilter(request, response);
    }
}