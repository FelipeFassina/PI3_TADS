package br.com.senac.buscamor.service;

// REGRA DE NEGOCIO

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.senac.buscamor.dto.request.NovaReservaDTO;
import br.com.senac.buscamor.dto.response.ReservaResumoDTO;
import br.com.senac.buscamor.mapper.ReservaMapper;
import br.com.senac.buscamor.model.Quarto;
import br.com.senac.buscamor.model.Reserva;
import br.com.senac.buscamor.model.StatusQuarto;
import br.com.senac.buscamor.model.StatusReserva;
import br.com.senac.buscamor.model.UserRole;
import br.com.senac.buscamor.model.Usuario;
import br.com.senac.buscamor.repository.ReservaRepository;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final QuartoService quartoService;
    private final ReservaMapper reservaMapper;

    public ReservaService(
        ReservaRepository reservaRepository,
        QuartoService quartoService,
        ReservaMapper reservaMapper
    ) {
        this.reservaRepository = reservaRepository;
        this.quartoService = quartoService;
        this.reservaMapper = reservaMapper;
    }

    @Transactional
    public ReservaResumoDTO criarReserva(NovaReservaDTO dto, Usuario cliente) {
        if (dto.dataCheckIn().isBefore(LocalDateTime.now().minusMinutes(5))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível reservar em uma data ou horário que já passou.");
        }
        if (!dto.dataCheckOut().isAfter(dto.dataCheckIn())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data/hora de check-out deve ser posterior ao check-in.");
        }

        Quarto quarto = quartoService.buscarEntidadePorId(dto.quartoId());
        if (quarto.getStatus() != StatusQuarto.ATIVO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este quarto não está disponível para reservas no momento.");
        }

        boolean ocupado = reservaRepository.existeConflitoDeHorario(
            quarto.getId(), dto.dataCheckIn(), dto.dataCheckOut()
        );
        if (ocupado) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este quarto já possui reserva no período selecionado.");
        }

        long horas = Duration.between(dto.dataCheckIn(), dto.dataCheckOut()).toHours();
        long periodos = Math.max(1, (long) Math.ceil(horas / 24.0));
        BigDecimal valorTotal = quarto.getPrecoDiaria().multiply(BigDecimal.valueOf(periodos));

        Reserva reserva = new Reserva();
        reserva.setUsuario(cliente);
        reserva.setQuarto(quarto);
        reserva.setDataCheckIn(dto.dataCheckIn());
        reserva.setDataCheckOut(dto.dataCheckOut());
        reserva.setValorTotal(valorTotal);
        reserva.setStatus(StatusReserva.PENDENTE);

        return reservaMapper.toResumoDTO(reservaRepository.save(reserva));
    }

    public List<ReservaResumoDTO> listarMinhasReservas(Usuario cliente) {
        return reservaRepository.findByUsuarioIdOrderByCriadaEmDesc(cliente.getId()).stream()
            .map(reservaMapper::toResumoDTO)
            .toList();
    }

    public List<ReservaResumoDTO> listarTodas() {
        return reservaRepository.findAll().stream()
            .map(reservaMapper::toResumoDTO)
            .toList();
    }

    @Transactional
    public ReservaResumoDTO cancelar(Long reservaId, Usuario usuarioSolicitante) {
        Reserva reserva = buscarEntidadePorId(reservaId);

        boolean isDono = reserva.getUsuario().getId().equals(usuarioSolicitante.getId());
        boolean isEquipe = usuarioSolicitante.getRole() == UserRole.FUNC
                        || usuarioSolicitante.getRole() == UserRole.ADMIN;

        if (!isDono && !isEquipe) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não tem permissão para cancelar esta reserva.");
        }

        if (reserva.getStatus() != StatusReserva.PENDENTE && reserva.getStatus() != StatusReserva.CONFIRMADA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível cancelar uma reserva com status " + reserva.getStatus());
        }

        reserva.setStatus(StatusReserva.CANCELADA);
        return reservaMapper.toResumoDTO(reservaRepository.save(reserva));
    }

    @Transactional
    public ReservaResumoDTO realizarCheckIn(Long reservaId, Usuario funcionario) {
        Reserva reserva = buscarEntidadePorId(reservaId);

        if (reserva.getStatus() != StatusReserva.CONFIRMADA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O check-in só pode ser realizado em reservas CONFIRMADAS (pagas).");
        }

        reserva.setStatus(StatusReserva.EM_ANDAMENTO);
        reserva.setDataHoraCheckInReal(LocalDateTime.now());
        reserva.setFuncionarioCheckIn(funcionario);

        return reservaMapper.toResumoDTO(reservaRepository.save(reserva));
    }

    @Transactional
    public ReservaResumoDTO realizarCheckOut(Long reservaId, Usuario funcionario) {
        Reserva reserva = buscarEntidadePorId(reservaId);

        if (reserva.getStatus() != StatusReserva.EM_ANDAMENTO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O check-out só pode ser realizado em reservas EM_ANDAMENTO.");
        }

        reserva.setStatus(StatusReserva.CONCLUIDA);
        reserva.setDataHoraCheckOutReal(LocalDateTime.now());
        reserva.setFuncionarioCheckOut(funcionario);

        return reservaMapper.toResumoDTO(reservaRepository.save(reserva));
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void cancelarReservasExpiradas() {
        LocalDateTime limite = LocalDateTime.now().minusMinutes(18);
        List<Reserva> expiradas = reservaRepository.findByStatusAndCriadaEmBefore(StatusReserva.PENDENTE, limite);

        for (Reserva reserva : expiradas) {
            reserva.setStatus(StatusReserva.CANCELADA);
        }

        if (!expiradas.isEmpty()) {
            reservaRepository.saveAll(expiradas);
        }
    }

    public Reserva buscarEntidadePorId(Long id) {
        return reservaRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva não encontrada."));
    }
}