package br.edu.ufersa.pw.todo.buggytrip.api.dtos.Bugueiro;

import java.time.OffsetDateTime;

public record BugueiroResponse(
        Long id,
        String nome,
        String email,
        String telefone,
        Long perfilId,
        OffsetDateTime dataCriacao,
        OffsetDateTime dataAtualizacao) {
}
