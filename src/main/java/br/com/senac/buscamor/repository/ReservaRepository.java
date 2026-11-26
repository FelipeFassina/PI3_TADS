package br.com.senac.buscamor.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.senac.buscamor.model.Reserva;
import br.com.senac.buscamor.model.StatusReserva;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByUsuarioIdOrderByCriadaEmDesc(Long usuarioId);

    List<Reserva> findByStatusOrderByDataCheckInAsc(StatusReserva status);

    List<Reserva> findByStatusAndCriadaEmBefore(StatusReserva status, LocalDateTime limite);

    @Query("""
        SELECT COUNT(r) > 0 FROM Reserva r
        WHERE r.quarto.id = :quartoId
          AND r.status NOT IN ('CANCELADA', 'CONCLUIDA', 'NAO_COMPARECEU')
          AND r.dataCheckIn < :dataCheckOut
          AND r.dataCheckOut > :dataCheckIn
    """)
    boolean existeConflitoDeHorario(
        @Param("quartoId") Long quartoId,
        @Param("dataCheckIn") LocalDateTime dataCheckIn,
        @Param("dataCheckOut") LocalDateTime dataCheckOut
    );
}
