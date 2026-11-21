package br.com.senac.buscamor.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.senac.buscamor.model.UserRole;
import br.com.senac.buscamor.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByCpf(String cpf);
    boolean existsByRole(UserRole role);
    List<Usuario> findByRole(UserRole role);
}