package br.com.senac.buscamor.dto.response;


import java.math.BigDecimal;

import br.com.senac.buscamor.model.StatusQuarto;

public record QuartoExibicaoDTO(

    Long id,
    String numero,
    String nome,
    String descricao,
    BigDecimal precoDiaria,
    String imagemUrl,
    StatusQuarto status

) {
    
}
