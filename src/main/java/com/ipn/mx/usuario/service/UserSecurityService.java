package com.ipn.mx.usuario.service;

import com.ipn.mx.usuario.domain.Rol;
import com.ipn.mx.usuario.domain.Usuario;
import com.ipn.mx.usuario.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserSecurityService implements UserDetailsService {
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado " + username));

        List<GrantedAuthority> permisos = new ArrayList<>();
        for (Rol rol : usuario.getRoles()) {
            permisos.add(new SimpleGrantedAuthority("ROLE_" + rol.getNombreRol()));
            if (rol.getNombreRol().equals("ADMIN")) {
                permisos.add(new SimpleGrantedAuthority("EVENTO_LEER"));
                permisos.add(new SimpleGrantedAuthority("EVENTO_CREAR"));
                permisos.add(new SimpleGrantedAuthority("EVENTO_ACTUALIZAR"));
                permisos.add(new SimpleGrantedAuthority("EVENTO_ELIMINAR"));
            } else if (rol.getNombreRol().equals("USER")) {
                permisos.add(new SimpleGrantedAuthority("EVENTO_LEER"));
            }
        }
        return User.builder()
                .username(usuario.getUsername())
                .password(usuario.getPassword())
                .authorities(permisos)
                .accountLocked(usuario.isBloqueado())
                .disabled(!usuario.isHabilitado())
                .build();
    }
}
