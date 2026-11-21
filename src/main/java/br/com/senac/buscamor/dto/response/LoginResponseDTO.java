package br.com.senac.buscamor.dto.response;


public record LoginResponseDTO(

    String token,
    String tipoToken,
    UsuarioPerfil usuario

) {}