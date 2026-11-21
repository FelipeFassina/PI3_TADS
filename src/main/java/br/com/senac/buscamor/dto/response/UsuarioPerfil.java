package br.com.senac.buscamor.dto.response;

import br.com.senac.buscamor.model.UserRole;

public record UsuarioPerfil(

    Long id,
    String nome,
    String email,
    String cpf,
    String telefone,
    UserRole role,
    boolean ativo

) {

}