package br.org.edu.ifrn.lojacarroadmapi.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "logs_auditoria")
public class LogAuditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String quemFez;
    private String cargo;
    private String acao;
    private String afetado;
    private String resultado;
    private LocalDateTime dataHora;

    public LogAuditoria() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getQuemFez() { return quemFez; }
    public void setQuemFez(String quemFez) { this.quemFez = quemFez; }

    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }

    public String getAcao() { return acao; }
    public void setAcao(String acao) { this.acao = acao; }

    public String getAfetado() { return afetado; }
    public void setAfetado(String afetado) { this.afetado = afetado; }

    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
}