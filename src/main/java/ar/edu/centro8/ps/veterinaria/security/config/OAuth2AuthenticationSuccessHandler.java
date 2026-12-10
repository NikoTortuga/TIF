package ar.edu.centro8.ps.veterinaria.security.config;

import ar.edu.centro8.ps.veterinaria.model.Role;
import ar.edu.centro8.ps.veterinaria.model.UserSec;
import ar.edu.centro8.ps.veterinaria.repository.IRoleRepository;
import ar.edu.centro8.ps.veterinaria.repository.IUserRepository;
import ar.edu.centro8.ps.veterinaria.utils.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private IRoleRepository roleRepository;

    @Autowired
    private JwtUtils jwtUtils;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        String registrationId = oauthToken.getAuthorizedClientRegistrationId();
        OAuth2User oauth2User = oauthToken.getPrincipal();

        String providerId = extractProviderId(registrationId, oauth2User);
        String email = oauth2User.getAttribute("email");
        String username = resolveUsername(registrationId, oauth2User, providerId, email);

        UserSec userSec = userRepository.findUserEntityByUsername(username)
                .orElseGet(() -> provisionOAuthUser(username, email, registrationId.toUpperCase(), providerId));

        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        userSec.getRolesList().forEach(role ->
                authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getRole()))
        );
        userSec.getRolesList().stream()
                .flatMap(role -> role.getPermissionsList().stream())
                .forEach(permission ->
                        authorities.add(new SimpleGrantedAuthority(permission.getPermissionName()))
                );

        Authentication jwtAuth = new UsernamePasswordAuthenticationToken(userSec.getUsername(), null, authorities);
        String jwt = jwtUtils.createToken(jwtAuth);

        String acceptHeader = request.getHeader("Accept");
        if (acceptHeader != null && acceptHeader.contains("text/html")) {
            String redirectUrl = "/#oauth2Token=" + URLEncoder.encode(jwt, StandardCharsets.UTF_8)
                    + "&username=" + URLEncoder.encode(userSec.getUsername(), StandardCharsets.UTF_8)
                    + "&provider=" + URLEncoder.encode(registrationId, StandardCharsets.UTF_8);
            response.sendRedirect(redirectUrl);
            return;
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("username", userSec.getUsername());
        body.put("provider", registrationId);
        body.put("message", "Login OAuth2 exitoso. Usa el token JWT en el header Authorization: Bearer <jwt>");
        body.put("jwt", jwt);
        body.put("status", true);

        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }

    private String extractProviderId(String registrationId, OAuth2User oauth2User) {
        if ("github".equalsIgnoreCase(registrationId)) {
            Object idAttr = oauth2User.getAttributes().get("id");
            return idAttr != null ? String.valueOf(idAttr) : oauth2User.getName();
        }
        Object subAttr = oauth2User.getAttribute("sub");
        return subAttr != null ? String.valueOf(subAttr) : oauth2User.getName();
    }

    private String resolveUsername(String registrationId, OAuth2User oauth2User, String providerId, String email) {
        if ("github".equalsIgnoreCase(registrationId)) {
            String login = oauth2User.getAttribute("login");
            return (login != null && !login.isBlank()) ? "gh_" + login : "gh_" + providerId;
        }
        return (email != null && !email.isBlank()) ? email : registrationId + "_" + providerId;
    }

    private UserSec provisionOAuthUser(String username, String email, String provider, String providerId) {
        Role defaultRole = roleRepository.findByRole("CLIENTE")
                .orElseThrow(() -> new RuntimeException("Rol CLIENTE no encontrado para usuario OAuth2"));

        UserSec newUser = new UserSec();
        newUser.setUsername(username);
        newUser.setEmail(email);
        newUser.setProvider(provider);
        newUser.setProviderId(providerId);
        newUser.setPassword("");
        newUser.setEnabled(true);
        newUser.setAccountNotExpired(true);
        newUser.setAccountNotLocked(true);
        newUser.setCredentialNotExpired(true);
        newUser.setRolesList(Set.of(defaultRole));
        return userRepository.save(newUser);
    }
}
