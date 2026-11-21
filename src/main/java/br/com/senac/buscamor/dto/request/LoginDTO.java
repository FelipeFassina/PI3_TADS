package br.com.senac.buscamor.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginDTO(

    @NotBlank(message = "Informe o e-mail")
    @Email(message = "Informe um e-mail válido")
    String email,

    @NotBlank(message = "Informe a senha")
    String senha

) {
}
