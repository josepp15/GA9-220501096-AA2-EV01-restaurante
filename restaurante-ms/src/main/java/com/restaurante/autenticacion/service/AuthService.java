package com.restaurante.autenticacion.service;

import com.restaurante.autenticacion.dto.LoginRequest;
import com.restaurante.autenticacion.dto.LoginResponse;
import com.restaurante.autenticacion.dto.RegistroRequest;
import com.restaurante.autenticacion.exception.UsuarioExistenteException;
import com.restaurante.autenticacion.model.Usuario;
import com.restaurante.autenticacion.repository.UsuarioRepository;
import com.restaurante.autenticacion.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public LoginResponse login(LoginRequest loginRequest) throws AuthenticationException {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        Usuario usuario = usuarioRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        String token = jwtService.generateToken(usuario.getUsername(), usuario.getRol());

        return LoginResponse.builder()
                .token(token)
                .username(usuario.getUsername())
                .rol(usuario.getRol())
                .nombre(usuario.getNombre())
                .apellido(usuario.getApellido())
                .build();
    }

    public Usuario registro(RegistroRequest registroRequest) throws UsuarioExistenteException {
        if (usuarioService.existsByUsername(registroRequest.getUsername())) {
            throw new UsuarioExistenteException("El nombre de usuario ya existe");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(registroRequest.getNombre());
        usuario.setApellido(registroRequest.getApellido());
        usuario.setUsername(registroRequest.getUsername());
        usuario.setPassword(registroRequest.getPassword()); // Se encriptará en el servicio
        usuario.setRol(registroRequest.getRol());
        usuario.setActivo(true);

        return usuarioService.save(usuario);
    }
}