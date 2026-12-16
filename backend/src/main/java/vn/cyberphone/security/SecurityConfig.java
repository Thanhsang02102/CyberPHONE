/**
 * Task: S1-06 | Trí
 */
package vn.cyberphone.security;

import java.util.List;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    // [S1-06] Khai báo bộ băm mật khẩu khi đăng ký/đổi mật khẩu | Trí
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // [S1-06] Cấu hình nguồn frontend được phép gọi API | Trí
    @Bean
    CorsConfigurationSource cors(
    @Value("${cyberphone.cors-origin}") String origin) {

        var cors = new CorsConfiguration();

        cors.setAllowedOrigins(List.of(origin));
        cors.setAllowedMethods(
        List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );
        cors.setAllowedHeaders(
        List.of("Authorization", "Content-Type", "Idempotency-Key", "X-Order-Token")
        );

        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors);

        return source;
    }

    // [S1-06] Định nghĩa chuỗi lọc JWT và quyền truy cập HTTP | Trí
    @Bean
    SecurityFilterChain api(HttpSecurity http, JwtFilter jwt)
    throws Exception {

        return http
        .csrf(csrf -> csrf.disable())
        .cors(cors -> {
        }
        )
        .sessionManagement(s ->         s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        )
        .authorizeHttpRequests(auth -> auth
        .requestMatchers("/api/auth/**").permitAll()
        .requestMatchers(
        HttpMethod.GET,
        "/api/products",
        "/api/products/*",
        "/api/categories"
        ).permitAll()
        .requestMatchers(HttpMethod.GET, "/api/store/payment-instructions").permitAll()
        .requestMatchers(HttpMethod.POST, "/api/webhooks/sepay").permitAll()
        .requestMatchers(HttpMethod.POST, "/api/orders/checkout").authenticated()
        .requestMatchers(HttpMethod.GET, "/api/orders/guest/*").permitAll()
        .requestMatchers(HttpMethod.GET,"/api/products/*/reviews","/api/products/*/images",
        "/api/products/*/specifications","/api/products/*/discounts").permitAll()
        .requestMatchers("/api/warehouse/**").authenticated()
        .requestMatchers("/api/staff/**").authenticated()
        .requestMatchers(HttpMethod.GET, "/api/admin/dashboard").authenticated()
        .requestMatchers("/api/admin/**").authenticated()
        .requestMatchers("/api/account/**").authenticated()
        .requestMatchers("/api/chat/**").authenticated()
        // Kiểm tra quyền chi tiết tiếp tục được thực hiện ở @PreAuthorize của REST Controller.
        .requestMatchers("/api/management/**").authenticated()
        .anyRequest().denyAll()
        )
        .exceptionHandling(e -> e
        .authenticationEntryPoint(
        (req, res, ex) ->         writeError(res, 401, "UNAUTHORIZED")
        )
        .accessDeniedHandler(
        (req, res, ex) ->         writeError(res, 403, "FORBIDDEN")
        )
        )
        .addFilterBefore(
        jwt,
        UsernamePasswordAuthenticationFilter.class
        )
        .build();
    }

    // [S1-06] Trả lỗi JSON 401/403 khi xác thực hoặc phân quyền thất bại | Trí
    private static void writeError(
    HttpServletResponse res,
    int status,
    String code) throws java.io.IOException {

        res.setStatus(status);
        res.setContentType("application/json;charset=UTF-8");

        res.getWriter().write(
        "{\"code\":\"" + code +
        "\",\"message\":\"Access denied\"" +
        ",\"details\":null,\"timestamp\":\"" +
        java.time.Instant.now().toString() +
        "\"}"
        );
    }
}
