package br.com.senac.buscamor.dto.request;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record NovaReservaDTO(

    @NotNull(message = "Informe o quarto")
    @Positive
    Long quartoId,

    @NotNull(message = "Informe a data de check-in")
    @Future(message = "O check-in deve ser futuro")
    LocalDateTime dataCheckIn,

    @NotNull(message = "Informe a data de check-out")
    @Future(message = "O check-out deve ser futuro")
    LocalDateTime dataCheckOut

) {
    
}
