package com.medicita.medicita.repository;

import com.medicita.medicita.dto.UsuarioResponse;
import com.medicita.medicita.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;
import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByNombreUsuario(String nombreUsuario);
    boolean existsByNombreUsuario(String nombreUsuario);

    // Lista usuarios con su persona y rol en una sola consulta
    @Query("""
            select new com.medicita.medicita.dto.UsuarioResponse(
                u.id, u.nombreUsuario, p.nombre, p.correo, r.nombreRol, u.activo)
            from Usuario u
            join u.persona p
            join u.rol r
            order by u.id
            """)
    List<UsuarioResponse> listarTodos();
    List<Usuario> findByPersonaId(Long idPersona);
}