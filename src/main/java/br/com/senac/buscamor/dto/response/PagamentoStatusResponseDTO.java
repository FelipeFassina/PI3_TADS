package br.com.senac.buscamor.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.com.senac.buscamor.model.MetodoPagamento;
import br.com.senac.buscamor.model.StatusPagamento;

public record PagamentoStatusResponseDTO(

    Long id,
    Long reservaId,
    BigDecimal valor,
    MetodoPagamento metodo,
    StatusPagamento status,
    LocalDateTime criadoEm,
    LocalDateTime pagoEm

) {
    
}
