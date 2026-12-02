
package com.itson.ecommerce.api.controller;

import com.itson.ecommerce.api.dto.LoginRequestDTO;
import com.itson.ecommerce.api.dto.LoginResponseDTO;
import com.itson.ecommerce.api.dto.RegistroRequestDTO;
import com.itson.ecommerce.api.dto.RegistroResponseDTO;
import com.itson.ecommerce.api.model.Usuario;
import com.itson.ecommerce.api.service.AutenticacionService;
import com.itson.ecommerce.api.service.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AutenticacionService autenticacionService;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            AutenticacionService autenticacionService) {

        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.autenticacionService = autenticacionService;
    }

    /**
     * Autentica al usuario y devuelve un JWT.
     *
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO solicitud) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        solicitud.correo(),
                        solicitud.contrasena()
                )
        );

        String token = jwtService.generarToken(authentication);

        LoginResponseDTO respuesta = new LoginResponseDTO(
                token,
                "Bearer",
                jwtService.obtenerDuracionSegundos()
        );

        return ResponseEntity.ok(respuesta);
    }

    /**
     * Registra una nueva cuenta de cliente.
     *
     * POST /api/auth/registro
     */
    @PostMapping("/registro")
    public ResponseEntity<RegistroResponseDTO> registrar(
            @Valid @RequestBody RegistroRequestDTO solicitud) {

        Usuario usuario = new Usuario();
        usuario.setNombre(solicitud.nombre());
        usuario.setCorreo(solicitud.correo());
        usuario.setTelefono(solicitud.telefono());
        usuario.setContrasena(solicitud.contrasena());

        // Reutilizamos la lógica existente de registro.
        autenticacionService.registrar(usuario);

        RegistroResponseDTO respuesta = new RegistroResponseDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol().name()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(respuesta);
    }
}
