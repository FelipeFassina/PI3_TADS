package br.com.senac.buscamor.dto.response;

public record PagamentoCheckoutResponseDTO(

    Long pagamentoId,
    String checkoutUrl,
    String status

) {
    
}