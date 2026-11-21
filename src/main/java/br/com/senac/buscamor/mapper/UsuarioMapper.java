package br.com.senac.buscamor.mapper;

import org.springframework.stereotype.Component;

import br.com.senac.buscamor.dto.request.CadastroUsuarioDTO;
import br.com.senac.buscamor.dto.response.UsuarioPerfil;
import br.com.senac.buscamor.model.UserRole;
import br.com.senac.buscamor.model.Usuario;

@Component
public class UsuarioMapper {

    public Usuario toEntity(CadastroUsuarioDTO dto, String senhaCriptografada, UserRole role) {
        return new Usuario(
            dto.nome(),
            dto.email(),
            dto.cpf(),
            senhaCriptografada,
            dto.telefone(),
            role
        );
    }

    public UsuarioPerfil toPerfilDTO(Usuario usuario) {
        return new UsuarioPerfil(
            usuario.getId(),
            usuario.getNome(),
            usuario.getEmail(),
            usuario.getCpf(),
            usuario.getTelefone(),
            usuario.getRole(),
            usuario.isAtivo()
        );
    }
}
