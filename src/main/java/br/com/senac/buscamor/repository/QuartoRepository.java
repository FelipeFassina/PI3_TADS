package br.com.senac.buscamor.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import br.com.senac.buscamor.model.Quarto;
import br.com.senac.buscamor.model.StatusQuarto;

@Repository
public interface QuartoRepository extends JpaRepository<Quarto, Long> {

    List<Quarto> findByStatus(StatusQuarto status);

    boolean existsByNumero(String numero);

    @Query("""
        SELECT q FROM Quarto q
        WHERE q.status = br.com.senac.buscamor.model.StatusQuarto.ATIVO
        AND q.id NOT IN (
            SELECT r.quarto.id FROM Reserva r
            WHERE r.status IN (
                br.com.senac.buscamor.model.StatusReserva.PENDENTE,
                br.com.senac.buscamor.model.StatusReserva.CONFIRMADA,
                br.com.senac.buscamor.model.StatusReserva.EM_ANDAMENTO
            )
            AND r.dataCheckIn < :checkOut
            AND r.dataCheckOut > :checkIn
        )
    """)
    List<Quarto> findDisponiveisNoPeriodo(
        @Param("checkIn") LocalDateTime checkIn,
        @Param("checkOut") LocalDateTime checkOut
    );
}