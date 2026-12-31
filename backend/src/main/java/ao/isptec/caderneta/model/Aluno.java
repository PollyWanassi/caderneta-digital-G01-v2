package ao.isptec.caderneta.model;

import java.time.LocalDate;

public class Aluno extends Pessoa {

    private Long id;
    private String numeroProcesso;
    private Long turmaId;
    private boolean activo;

    public Aluno(Long id, String numeroProcesso, String nome,
                 LocalDate dataNascimento, String sexo,
                 String contacto, long turmaId, boolean activo) {

        super(nome, dataNascimento, sexo, contacto);

        this.id = id;
        this.numeroProcesso = numeroProcesso;
        this.turmaId = turmaId;
        this.activo = activo;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNumeroProcesso() {
        return numeroProcesso;
    }

    public void setNumeroProcesso(String numeroProcesso) {
        this.numeroProcesso = numeroProcesso;
    }

    public Long getTurmaId() {
        return turmaId;
    }

    public void setTurmaId(long turmaId) {
        this.turmaId = turmaId;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
