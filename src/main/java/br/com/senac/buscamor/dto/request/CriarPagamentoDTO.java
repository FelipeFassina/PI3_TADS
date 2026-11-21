package br.com.senac.buscamor.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CriarPagamentoDTO(

    @NotNull(message = "Informe a reserva")
    @Positive
    Long reservaId

){
    
}
