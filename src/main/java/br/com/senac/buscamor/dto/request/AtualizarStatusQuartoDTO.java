package br.com.senac.buscamor.dto.request;


import br.com.senac.buscamor.model.StatusQuarto;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusQuartoDTO(

    @NotNull(message = "Informe o status do quarto")
    StatusQuarto status

) {
    
}
