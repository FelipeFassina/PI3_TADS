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
        Quarto quarto = buscarEntidadePorId(id);
        return quartoMapper.toExibicaoDTO(quarto);
    }

    public List<QuartoExibicaoDTO> listarDisponiveis(LocalDateTime checkIn, LocalDateTime checkOut) {
        if (!checkOut.isAfter(checkIn)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O horário de check-out deve ser posterior ao check-in.");
        }

        return quartoRepository.findDisponiveisNoPeriodo(checkIn, checkOut).stream()
            .map(quartoMapper::toExibicaoDTO)
            .toList();
    }

    @Transactional
    public QuartoExibicaoDTO cadastrar(CadastrarQuartoDTO dto) {
        validarNumeroUnico(dto.numero(), null);

        Quarto quarto = quartoMapper.toEntity(dto);
        return quartoMapper.toExibicaoDTO(quartoRepository.save(quarto));
    }

    @Transactional
    public QuartoExibicaoDTO atualizar(Long id, CadastrarQuartoDTO dto) {
        Quarto quarto = buscarEntidadePorId(id);
        validarNumeroUnico(dto.numero(), id);

        quartoMapper.atualizarEntidade(quarto, dto);
        return quartoMapper.toExibicaoDTO(quartoRepository.save(quarto));
    }

    @Transactional
    public QuartoExibicaoDTO alterarStatus(Long id, StatusQuarto novoStatus) {
        Quarto quarto = buscarEntidadePorId(id);
        quarto.setStatus(novoStatus);
        return quartoMapper.toExibicaoDTO(quartoRepository.save(quarto));
    }

    public Quarto buscarEntidadePorId(Long id) {
        return quartoRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Suíte não encontrada."));
    }

    private void validarNumeroUnico(String numeroInformado, Long idIgnorado) {
        if (numeroInformado == null || !numeroInformado.matches("\\d+")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O número da suíte deve conter apenas algarismos numéricos.");
        }

        int valorNovo = Integer.parseInt(numeroInformado);

        boolean jaExiste = quartoRepository.findAll().stream()
            .filter(q -> idIgnorado == null || !q.getId().equals(idIgnorado))
            .anyMatch(q -> q.getNumero() != null
                && q.getNumero().matches("\\d+")
                && Integer.parseInt(q.getNumero()) == valorNovo);

        if (jaExiste) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Já existe uma suíte cadastrada com o número " + numeroInformado + " (equivalente a " + String.format("%02d", valorNovo) + ")."
            );
        }
    }
}