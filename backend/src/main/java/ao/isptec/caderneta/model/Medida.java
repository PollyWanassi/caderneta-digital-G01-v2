package ao.isptec.caderneta.model;

import java.time.LocalDate;

public class Medida {

    private long id;
    private long ocorrenciaId;
    private long alunoId;
    private String descricao;
    private String decisao;
    private LocalDate dataDecisao;
    private LocalDate prazo;
    private String estado;
    private LocalDate dataCumprimento;

    public Medida() {
    }

    public Medida(
            long id,
            long ocorrenciaId,
            long alunoId,
            String descricao,
            String decisao,
            LocalDate dataDecisao,
            LocalDate prazo,
            String estado,
            LocalDate dataCumprimento) {

        this.id = id;
        this.ocorrenciaId = ocorrenciaId;
        this.alunoId = alunoId;
        this.descricao = descricao;
        this.decisao = decisao;
        this.dataDecisao = dataDecisao;
        this.prazo = prazo;
        this.estado = estado;
        this.dataCumprimento = dataCumprimento;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getOcorrenciaId() {
        return ocorrenciaId;
    }

    public void setOcorrenciaId(long ocorrenciaId) {
        this.ocorrenciaId = ocorrenciaId;
    }

    public long getAlunoId() {
        return alunoId;
    }

    public void setAlunoId(long alunoId) {
        this.alunoId = alunoId;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getDecisao() {
        return decisao;
    }

    public void setDecisao(String decisao) {
        this.decisao = decisao;
    }

    public LocalDate getDataDecisao() {
        return dataDecisao;
    }

    public void setDataDecisao(LocalDate dataDecisao) {
        this.dataDecisao = dataDecisao;
    }

    public LocalDate getPrazo() {
        return prazo;
    }

    public void setPrazo(LocalDate prazo) {
        this.prazo = prazo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDate getDataCumprimento() {
        return dataCumprimento;
    }

    public void setDataCumprimento(LocalDate dataCumprimento) {
        this.dataCumprimento = dataCumprimento;
    }

    public void marcarCumprida() {
        this.estado = "CUMPRIDA";
        this.dataCumprimento = LocalDate.now();
    }
}