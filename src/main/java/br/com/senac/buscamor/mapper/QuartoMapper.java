package br.com.senac.buscamor.mapper;

import org.springframework.stereotype.Component;

import br.com.senac.buscamor.dto.request.CadastrarQuartoDTO;
import br.com.senac.buscamor.dto.response.QuartoExibicaoDTO;
import br.com.senac.buscamor.model.Quarto;
import br.com.senac.buscamor.model.StatusQuarto;

@Component
public class QuartoMapper {

    public Quarto toEntity(CadastrarQuartoDTO dto) {
        Quarto quarto = new Quarto();
        quarto.setNumero(dto.numero());
        quarto.setNome(dto.nome());
        quarto.setCaracteristicas(dto.caracteristicas());
        quarto.setTituloDescricao(dto.tituloDescricao());
        quarto.setDescricaoDetalhada(dto.descricaoDetalhada());
        quarto.setPrecoDiaria(dto.precoDiaria());
        quarto.setImagemUrl(dto.imagemUrl());
        quarto.setStatus(StatusQuarto.ATIVO);
        return quarto;
    }

    public void atualizarEntidade(Quarto quarto, CadastrarQuartoDTO dto) {
        quarto.setNumero(dto.numero());
        quarto.setNome(dto.nome());
        quarto.setCaracteristicas(dto.caracteristicas());
        quarto.setTituloDescricao(dto.tituloDescricao());
        quarto.setDescricaoDetalhada(dto.descricaoDetalhada());
        quarto.setPrecoDiaria(dto.precoDiaria());
        if (dto.imagemUrl() != null && !dto.imagemUrl().isBlank()) {
            quarto.setImagemUrl(dto.imagemUrl());
        }
    }

    public QuartoExibicaoDTO toExibicaoDTO(Quarto quarto) {
        return new QuartoExibicaoDTO(
            quarto.getId(),
            quarto.getNumero(),
            quarto.getNome(),
            quarto.getCaracteristicas(),
            quarto.getTituloDescricao(),
            quarto.getDescricaoDetalhada(),
            quarto.getPrecoDiaria(),
            quarto.getImagemUrl(),
            quarto.getStatus()
        );
    }
}