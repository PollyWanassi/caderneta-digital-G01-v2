
package ao.isptec.caderneta.model;

public record Turma(
    long id,
    String nome,
    String anoLectivo,
    long turnoId,
    long cursoId,
    long classeId
) {
}
