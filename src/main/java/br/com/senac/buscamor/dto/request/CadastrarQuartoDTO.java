package br.com.senac.buscamor.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record CadastrarQuartoDTO(
    @NotBlank(message = "O número da suíte é obrigatório.")
    @Pattern(regexp = "^[0-9]+$", message = "O número da suíte deve conter apenas números.")
    String numero,

    @NotBlank(message = "O nome da suíte é obrigatório.")
    String nome,

    @NotBlank(message = "As características da suíte são obrigatórias.")
    String caracteristicas,

    @NotBlank(message = "O título da descrição é obrigatório.")
    String tituloDescricao,

    @NotBlank(message = "A descrição detalhada é obrigatória.")
    String descricaoDetalhada,

    @NotNull(message = "O preço é obrigatório.")
    @Positive(message = "O preço deve ser maior que zero.")
    BigDecimal precoDiaria,

    String imagemUrl
) {

}