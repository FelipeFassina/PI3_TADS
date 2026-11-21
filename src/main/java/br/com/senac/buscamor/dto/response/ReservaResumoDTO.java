package br.com.senac.buscamor.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.com.senac.buscamor.model.StatusReserva;

public record ReservaResumoDTO(

    Long id,

    LocalDateTime dataCheckIn,
    LocalDateTime dataCheckOut,

    LocalDateTime dataHoraCheckInReal,
    LocalDateTime dataHoraCheckOutReal,

    BigDecimal valorTotal,

    StatusReserva status,

    Long quartoId,
    String numeroQuarto,
    String nomeQuarto,

    String nomeCliente,

    LocalDateTime criadaEm

) {
    
}
