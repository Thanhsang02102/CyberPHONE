/**
 * Task: S1-06 | Trí
 */
package vn.cyberphone.security;

import java.io.IOException;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwt;
    private final AccountUserDetailsService details;

    // [S1-06] Gắn JwtService và dịch vụ đọc tài khoản cho bộ lọc JWT | Trí
    public JwtFilter(
    JwtService jwt,
    AccountUserDetailsService details) {

        this.jwt = jwt;
        this.details = details;
    }

    // [S1-06] Kiểm tra Bearer JWT trên mỗi request trước khi vào REST API | Trí
    @Override

    protected void doFilterInternal(
    HttpServletRequest req,
    HttpServletResponse res,
    FilterChain chain) throws ServletException, IOException {

        String header = req.getHeader("Authorization");

        if (header != null
        && header.startsWith("Bearer ")
        && SecurityContextHolder.getContext().getAuthentication() == null) {

            try {
                Long id = jwt.verifyAndGetUserId(header.substring(7));

                UserDetails user = details.loadUserByUsername(id.toString());

                if (user.isEnabled()) {
                    var auth = new UsernamePasswordAuthenticationToken(
                    user,
                    null,
                    user.getAuthorities()
                    );

                    auth.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(req)
                    );

                    SecurityContextHolder.getContext().setAuthentication(auth);
                }

            }
            catch (JwtException
            | IllegalArgumentException
            | org.springframework.security.core.userdetails.UsernameNotFoundException ex) {

                SecurityContextHolder.clearContext();
            }
        }

        chain.doFilter(req, res);
    }
}
