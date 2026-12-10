package br.ufba.matc76.atividade1.repository;

import br.ufba.matc76.atividade1.model.Chamado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChamadoRepository extends JpaRepository<Chamado, Long>{
    List<Chamado> findBySetorIgnoreCase(String setor);

    List<Chamado> findByPrioridadeIgnoreCase(String prioridade);

    List<Chamado> findByTituloContainingIgnoreCase(String texto);

    List<Chamado> findByPrioridadeIgnoreCaseAndStatusIgnoreCase();

    @Query("SELECT c.status, COUNT(c) FROM Chamado c GROUP BY c.status")
    List<Object[]> contarChamadosPorStatus();
}