package com.ejemplo.crud.service;

import com.ejemplo.crud.dto.UsuarioDTO;
import com.ejemplo.crud.entity.Usuario;
import com.ejemplo.crud.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<UsuarioDTO> listarTodos() {
        return repo.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public UsuarioDTO obtenerPorId(Long id) {
        Usuario u = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
        return toDTO(u);
    }

    @Override
    public UsuarioDTO crear(UsuarioDTO dto) {
        if (repo.existsByEmail(dto.getEmail()))
            throw new RuntimeException("El email ya está registrado: " + dto.getEmail());

        Usuario u = Usuario.builder()
                .nombre(dto.getNombre())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .rol(dto.getRol() != null ? dto.getRol() : "ROLE_USER")
                .activo(true)
                .build();

        return toDTO(repo.save(u));
    }

    @Override
    public UsuarioDTO actualizar(Long id, UsuarioDTO dto) {
        Usuario u = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));

        u.setNombre(dto.getNombre());
        u.setEmail(dto.getEmail());

        if (dto.getPassword() != null && !dto.getPassword().isBlank())
            u.setPassword(passwordEncoder.encode(dto.getPassword()));

        if (dto.getRol() != null)
            u.setRol(dto.getRol());

        return toDTO(repo.save(u));
    }

    @Override
    public void eliminar(Long id) {
        if (!repo.existsById(id))
            throw new RuntimeException("Usuario no encontrado con id: " + id);
        repo.deleteById(id);
    }

    // Mapper Entity -> DTO (sin exponer password)
    private UsuarioDTO toDTO(Usuario u) {
        return UsuarioDTO.builder()
                .id(u.getId())
                .nombre(u.getNombre())
                .email(u.getEmail())
                .rol(u.getRol())
                .activo(u.isActivo())
                .build();
    }
}
