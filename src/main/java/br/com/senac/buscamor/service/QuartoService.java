package br.com.senac.buscamor.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.senac.buscamor.dto.request.CadastrarQuartoDTO;
import br.com.senac.buscamor.dto.response.QuartoExibicaoDTO;
import br.com.senac.buscamor.mapper.QuartoMapper;
import br.com.senac.buscamor.model.Quarto;
import br.com.senac.buscamor.model.StatusQuarto;
import br.com.senac.buscamor.repository.QuartoRepository;

@Service
public class QuartoService {

    private final QuartoRepository quartoRepository;
    private final QuartoMapper quartoMapper;

    public QuartoService(QuartoRepository quartoRepository, QuartoMapper quartoMapper) {
        this.quartoRepository = quartoRepository;
        this.quartoMapper = quartoMapper;
    }

    @Transactional
    public QuartoExibicaoDTO cadastrar(CadastrarQuartoDTO dto) {
        if (quartoRepository.existsByNumero(dto.numero())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Já existe um quarto cadastrado com o número " + dto.numero());
        }

        Quarto quarto = quartoMapper.toEntity(dto);
        return quartoMapper.toExibicaoDTO(quartoRepository.save(quarto));
    }

    @Transactional
    public QuartoExibicaoDTO atualizar(Long id, CadastrarQuartoDTO dto) {
        Quarto quarto = buscarEntidadePorId(id);

        if (!quarto.getNumero().equals(dto.numero()) && quartoRepository.existsByNumero(dto.numero())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Já existe outro quarto com o número " + dto.numero());
        }

        quarto.setNumero(dto.numero());
        quarto.setNome(dto.nome());
        quarto.setDescricao(dto.descricao());
        quarto.setPrecoDiaria(dto.precoDiaria());
        if (dto.imagemUrl() != null && !dto.imagemUrl().isBlank()) {
            quarto.setImagemUrl(dto.imagemUrl());
        }

        return quartoMapper.toExibicaoDTO(quartoRepository.save(quarto));
    }

    @Transactional
    public QuartoExibicaoDTO atualizarStatus(Long id, StatusQuarto novoStatus) {
        Quarto quarto = buscarEntidadePorId(id);
        quarto.setStatus(novoStatus);
        return quartoMapper.toExibicaoDTO(quartoRepository.save(quarto));
    }

    public List<QuartoExibicaoDTO> listarAtivos() {
        return quartoRepository.findByStatus(StatusQuarto.ATIVO).stream()
            .map(quartoMapper::toExibicaoDTO)
            .toList();
    }

    public List<QuartoExibicaoDTO> listarTodos() {
        return quartoRepository.findAll().stream()
            .map(quartoMapper::toExibicaoDTO)
            .toList();
    }

    public QuartoExibicaoDTO buscarPorId(Long id) {
        return quartoMapper.toExibicaoDTO(buscarEntidadePorId(id));
    }

public List<QuartoExibicaoDTO> buscarDisponiveis(LocalDateTime checkIn, LocalDateTime checkOut) {
        if (checkIn.isBefore(LocalDateTime.now().minusMinutes(5))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível buscar disponibilidade para datas ou horários passados.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data de check-out deve ser posterior ao check-in.");
        }
        return quartoRepository.buscarDisponiveisNoPeriodo(checkIn, checkOut).stream()
            .map(quartoMapper::toExibicaoDTO)
            .toList();
    }

    public Quarto buscarEntidadePorId(Long id) {
        return quartoRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quarto não encontrado."));
    }
}
