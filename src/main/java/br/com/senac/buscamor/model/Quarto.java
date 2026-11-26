package br.com.senac.buscamor.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "quartos")
public class Quarto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 1000)
    private String caracteristicas;

    @Column(length = 150)
    private String tituloDescricao;

    @Column(length = 1000)
    private String descricaoDetalhada;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precoDiaria;

    @Column(length = 500)
    private String imagemUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusQuarto status = StatusQuarto.ATIVO;

    public Quarto() {
    }

    public Long getId() { 
        return id; 
    }
    public void setId(Long id) { 
        this.id = id; 
    }
    public String getNumero() {
         return numero; 
        }
    public void setNumero(String numero) { 
        this.numero = numero; 
    }
    public String getNome() { 
        return nome; 
    }
    public void setNome(String nome) { 
        this.nome = nome;
     }

    public String getCaracteristicas() {
        return caracteristicas;
    }

    public void setCaracteristicas(String caracteristicas) {
        this.caracteristicas = caracteristicas;
    }

    public String getTituloDescricao() {
        return tituloDescricao;
    }

    public void setTituloDescricao(String tituloDescricao) {
        this.tituloDescricao = tituloDescricao;
    }

    public String getDescricaoDetalhada() {
        return descricaoDetalhada;
    }

    public void setDescricaoDetalhada(String descricaoDetalhada) {
        this.descricaoDetalhada = descricaoDetalhada;
    }

    public BigDecimal getPrecoDiaria() { 
        return precoDiaria; 
    }
    public void setPrecoDiaria(BigDecimal precoDiaria) { 
        this.precoDiaria = precoDiaria; 
    }
    public String getImagemUrl() { 
        return imagemUrl; 
    }
    public void setImagemUrl(String imagemUrl) { 
        this.imagemUrl = imagemUrl; 
    }
    public StatusQuarto getStatus() { 
        return status; 
    }
    public void setStatus(StatusQuarto status) { 
        this.status = status; 
    }
}