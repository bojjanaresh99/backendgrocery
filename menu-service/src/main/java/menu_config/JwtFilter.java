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

        // 🔍 DEBUG LOG
        System.out.println("Authorization Header: " + authHeader);

        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            String token = authHeader.substring(7);

            try {
                Long vendorId = jwtUtil.extractVendorId(token);

                // 🔍 DEBUG LOG
                System.out.println("Extracted vendorId: " + vendorId);

                if (vendorId != null) {
                    req.setAttribute("vendorId", vendorId);
                }

            } catch (Exception e) {
                e.printStackTrace(); // 🔍 debug error
                res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid Token");
                return;
            }
        } else {
            System.out.println("No Authorization header found");
        }

        chain.doFilter(request, response);
    }
}