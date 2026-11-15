package br.edu.ufersa.pw.todo.buggytrip.api.dtos.Bugueiro;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BugueiroRequest(
        @NotBlank @Size(max = 100) String nome,
        @NotBlank @Email @Size(max = 150) String email,
        @Size(max = 20) String telefone) {
}
