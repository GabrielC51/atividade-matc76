package br.ufba.matc76.atividade1.repository;

import br.ufba.matc76.atividade1.model.Chamado;
import br.ufba.matc76.atividade1.model.Prioridade;
import br.ufba.matc76.atividade1.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChamadoRepository extends JpaRepository<Chamado, Long>{
    List<Chamado> findBySetorIgnoreCase(String setor);

    List<Chamado> findByPrioridade(Prioridade prioridade);

    List<Chamado> findByTituloContainingIgnoreCase(String texto);

    List<Chamado> findByPrioridadeAndStatusNot(Prioridade prioridade, Status status);

    @Query("SELECT c.status, COUNT(c) FROM Chamado c GROUP BY c.status")
    List<Object[]> contarChamadosPorStatus();
}