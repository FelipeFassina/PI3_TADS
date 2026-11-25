package br.com.senac.buscamor.dto.request;

import java.time.LocalDateTime;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record NovaReservaDTO(

    @NotNull(message = "Informe o quarto")
    @Positive
    Long quartoId,

    @NotNull(message = "Informe a data de check-in")
    @FutureOrPresent(message = "Não é possível agendar em datas ou horários passados")
    LocalDateTime dataCheckIn,

    @NotNull(message = "Informe a data de check-out")
    @FutureOrPresent(message = "O check-out deve ser no presente ou futuro")
    LocalDateTime dataCheckOut)
     {
    
}
