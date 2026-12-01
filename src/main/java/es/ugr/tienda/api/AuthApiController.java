package es.ugr.tienda.api;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Devuelve quién es el usuario autenticado y sus roles */
@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    /** 200 con {"username":"admin","roles":["ROLE_ADMIN"],"admin":true};*/
    @GetMapping("/me")
    public Map<String, Object> me(Authentication auth) {
        List<String> roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("username", auth.getName());
        body.put("roles", roles);
        body.put("admin", roles.contains("ROLE_ADMIN"));
        return body;
    }
}