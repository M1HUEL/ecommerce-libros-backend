package com.itson.ecommerce.api.service;

import com.itson.ecommerce.api.dto.ActualizarPerfilRequestDTO;
import com.itson.ecommerce.api.dto.CambiarContrasenaRequestDTO;
import com.itson.ecommerce.api.model.Usuario;
import com.itson.ecommerce.api.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestión del perfil del cliente autenticado.
 *
 * La identidad siempre proviene del correo incluido en el JWT;
 * el cliente no puede indicar el usuario que desea modificar.
 */
@Service
public class PerfilService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public PerfilService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Recupera el perfil asociado al correo autenticado. */
    @Transactional(readOnly = true)
    public Usuario obtener(String correo) {

        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La cuenta no existe."
                ));
    }

    /** Actualiza el nombre y el teléfono del cliente autenticado. */
    @Transactional
    public Usuario actualizar(
            String correo,
            ActualizarPerfilRequestDTO solicitud) {

        Usuario usuario = obtener(correo);

        usuario.setNombre(solicitud.nombre().trim());
        usuario.setTelefono(solicitud.telefono().trim());

        return usuarioRepository.save(usuario);
    }

    /** Cambia la contraseña después de verificar la contraseña actual. */
    @Transactional
    public void cambiarContrasena(
            String correo,
            CambiarContrasenaRequestDTO solicitud) {

        Usuario usuario = obtener(correo);

        if (!passwordEncoder.matches(
                solicitud.contrasenaActual(),
                usuario.getContrasena())) {

            throw new IllegalArgumentException(
                    "La contraseña actual no es correcta."
            );
        }

        if (passwordEncoder.matches(
                solicitud.contrasenaNueva(),
                usuario.getContrasena())) {

            throw new IllegalArgumentException(
                    "La nueva contraseña debe ser diferente a la actual."
            );
        }

        usuario.setContrasena(
                passwordEncoder.encode(solicitud.contrasenaNueva()));

        usuarioRepository.save(usuario);
    }
}
