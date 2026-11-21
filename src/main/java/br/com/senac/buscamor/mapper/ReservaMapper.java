package br.com.senac.buscamor.mapper;

import org.springframework.stereotype.Component;

import br.com.senac.buscamor.dto.response.ReservaResumoDTO;
import br.com.senac.buscamor.model.Reserva;

@Component
public class ReservaMapper {

    public ReservaResumoDTO toResumoDTO(Reserva reserva) {
        return new ReservaResumoDTO(
            reserva.getId(),
            reserva.getDataCheckIn(),
            reserva.getDataCheckOut(),
            reserva.getDataHoraCheckInReal(),
            reserva.getDataHoraCheckOutReal(),
            reserva.getValorTotal(),
            reserva.getStatus(),
            reserva.getQuarto().getId(),
            reserva.getQuarto().getNumero(),
            reserva.getQuarto().getNome(),
            reserva.getUsuario().getNome(),
            reserva.getCriadaEm()
        );
    }
}