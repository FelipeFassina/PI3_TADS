package br.com.senac.buscamor.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dataCheckIn;

    @Column(nullable = false)
    private LocalDateTime dataCheckOut;

    private LocalDateTime dataHoraCheckInReal;
    private LocalDateTime dataHoraCheckOutReal;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusReserva status = StatusReserva.PENDENTE;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadaEm;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quarto_id", nullable = false)
    private Quarto quarto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "funcionario_checkin_id")
    private Usuario funcionarioCheckIn;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "funcionario_checkout_id")
    private Usuario funcionarioCheckOut;

    public Reserva() {
    }

    @PrePersist
    protected void aoCriar() {
        if (criadaEm == null) {
            criadaEm = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getDataCheckIn() { return dataCheckIn; }
    public void setDataCheckIn(LocalDateTime dataCheckIn) { this.dataCheckIn = dataCheckIn; }
    public LocalDateTime getDataCheckOut() { return dataCheckOut; }
    public void setDataCheckOut(LocalDateTime dataCheckOut) { this.dataCheckOut = dataCheckOut; }
    public LocalDateTime getDataHoraCheckInReal() { return dataHoraCheckInReal; }
    public void setDataHoraCheckInReal(LocalDateTime dataHoraCheckInReal) { this.dataHoraCheckInReal = dataHoraCheckInReal; }
    public LocalDateTime getDataHoraCheckOutReal() { return dataHoraCheckOutReal; }
    public void setDataHoraCheckOutReal(LocalDateTime dataHoraCheckOutReal) { this.dataHoraCheckOutReal = dataHoraCheckOutReal; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public StatusReserva getStatus() { return status; }
    public void setStatus(StatusReserva status) { this.status = status; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public void setCriadaEm(LocalDateTime criadaEm) { this.criadaEm = criadaEm; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public Quarto getQuarto() { return quarto; }
    public void setQuarto(Quarto quarto) { this.quarto = quarto; }
    public Usuario getFuncionarioCheckIn() { return funcionarioCheckIn; }
    public void setFuncionarioCheckIn(Usuario funcionarioCheckIn) { this.funcionarioCheckIn = funcionarioCheckIn; }
    public Usuario getFuncionarioCheckOut() { return funcionarioCheckOut; }
    public void setFuncionarioCheckOut(Usuario funcionarioCheckOut) { this.funcionarioCheckOut = funcionarioCheckOut; }
}
