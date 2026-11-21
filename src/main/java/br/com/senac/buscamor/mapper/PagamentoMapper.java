package br.com.senac.buscamor.mapper;

import org.springframework.stereotype.Component;

import br.com.senac.buscamor.dto.response.PagamentoStatusResponseDTO;
import br.com.senac.buscamor.model.Pagamento;

@Component
public class PagamentoMapper {

    public PagamentoStatusResponseDTO toStatusDTO(Pagamento pagamento) {
        return new PagamentoStatusResponseDTO(
            pagamento.getId(),
            pagamento.getReserva().getId(),
            pagamento.getValor(),
            pagamento.getMetodo(),
            pagamento.getStatus(),
            pagamento.getCriadoEm(),
            pagamento.getPagoEm()
        );
    }
}
