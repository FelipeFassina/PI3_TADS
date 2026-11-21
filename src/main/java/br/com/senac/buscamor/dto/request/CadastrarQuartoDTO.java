package br.com.senac.buscamor.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CadastrarQuartoDTO(

    @NotBlank(message = "O número do quarto é obrigatório")
    String numero,

    @NotBlank(message = "O nome do quarto é obrigatório")
    String nome,

    @Size(max = 1000)
    String descricao,

    @NotNull(message = "O preço é obrigatório")
    @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
    BigDecimal precoDiaria,

    @Size(max = 500)
    String imagemUrl

) {

}