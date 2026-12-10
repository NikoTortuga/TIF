package ar.edu.centro8.ps.veterinaria.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("denyAll()")
public class SaludoController {

    @GetMapping("/decirhola")
    @PreAuthorize("permitAll()")
    public String decirHola() {
        return "Hola! Este endpoint de la Veterinaria es publico";
    }

    @GetMapping("/decirholasec")
    @PreAuthorize("isAuthenticated()")
    public String decirHolaSec(Authentication authentication) {
        return "Hola " + authentication.getName() + "! Este endpoint esta securizado";
    }
}
