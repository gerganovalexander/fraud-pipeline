package com.company.riskengine.rest.configuration.security;

import com.company.riskengine.core.security.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

  private static final String HEADER_START_VALUE = "Bearer ";
  private static final String EMAIL_ATTRIBUTE = "email";
  private static final int TOKEN_BEGINNING_INDEX = 7;

  private final JwtService jwtService;

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {

    String header = request.getHeader(HttpHeaders.AUTHORIZATION);
    if (header == null || !header.startsWith(HEADER_START_VALUE)) {
      filterChain.doFilter(request, response);
      return;
    }

    String token = header.substring(TOKEN_BEGINNING_INDEX);
    Optional<String> optionalEmail = jwtService.validateAndGetEmail(token);

    if (optionalEmail.isPresent()) {
      String email = optionalEmail.get();

      UsernamePasswordAuthenticationToken auth =
          new UsernamePasswordAuthenticationToken(email, null, List.of());

      SecurityContextHolder.getContext().setAuthentication(auth);

      request.setAttribute(EMAIL_ATTRIBUTE, email);
    } else {
      response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
      response.getWriter().write("{\"error\":\"invalid_token\"}");
      return;
    }

    filterChain.doFilter(request, response);
  }
}
