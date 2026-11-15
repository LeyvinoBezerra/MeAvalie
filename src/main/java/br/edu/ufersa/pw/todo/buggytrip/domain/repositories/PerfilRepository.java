package br.edu.ufersa.pw.todo.buggytrip.domain.repositories;

import br.edu.ufersa.pw.todo.buggytrip.domain.entities.Perfil;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PerfilRepository extends JpaRepository<Perfil, Long> {
    Optional<Perfil> findByNome(String nome);
}
