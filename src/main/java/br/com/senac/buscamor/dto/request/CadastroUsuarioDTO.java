package br.com.senac.buscamor.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CadastroUsuarioDTO(

    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 120)
    String nome,

    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "Informe um e-mail válido")
    String email,

    @NotBlank(message = "O CPF é obrigatório")
    @Size(min = 11, max = 14, message = "Informe um CPF válido")
    String cpf,

    @NotBlank(message = "O telefone é obrigatório")
    String telefone,

    @NotBlank(message = "A senha é obrigatória")
    @Size(min = 8, message = "A senha deve ter pelo menos 8 caracteres")
    String senha

) {
    
}
