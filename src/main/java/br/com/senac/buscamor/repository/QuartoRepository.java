package br.com.senac.buscamor.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.senac.buscamor.model.Quarto;
import br.com.senac.buscamor.model.StatusQuarto;

public interface QuartoRepository extends JpaRepository<Quarto, Long> {

    List<Quarto> findByStatus(StatusQuarto status);

    boolean existsByNumero(String numero);

    @Query("""
        SELECT q FROM Quarto q
        WHERE q.status = 'ATIVO'
          AND q.id NOT IN (
              SELECT r.quarto.id FROM Reserva r
              WHERE r.status NOT IN ('CANCELADA', 'CONCLUIDA', 'NAO_COMPARECEU')
                AND r.dataCheckIn < :dataCheckOut
                AND r.dataCheckOut > :dataCheckIn
          )
    """)
    List<Quarto> buscarDisponiveisNoPeriodo(
        @Param("dataCheckIn") LocalDateTime dataCheckIn,
        @Param("dataCheckOut") LocalDateTime dataCheckOut
    );
}

    

