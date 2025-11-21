package verso.caixa.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import verso.caixa.dto.ResponseSimulationByProductAndDayDTO;
import verso.caixa.entity.Simulation;

import java.util.List;

@ApplicationScoped
public class SimulationDAO implements PanacheRepository<Simulation> {

    @PersistenceContext
    EntityManager entityManager;

    public List<ResponseSimulationByProductAndDayDTO> findSimulationsByProductAndDay() {
        String jpql = """
            SELECT NEW verso.caixa.dto.ResponseSimulationByProductAndDayDTO(
                p.name,
                CAST(s.simulationDate AS LocalDate),
                COUNT(s),
                AVG(s.finalValue)
            )
            FROM Simulation s
            JOIN s.product p
            GROUP BY p.name, CAST(s.simulationDate AS LocalDate)
            ORDER BY CAST(s.simulationDate AS LocalDate) DESC, p.name
            """;

        return entityManager.createQuery(jpql, ResponseSimulationByProductAndDayDTO.class)
                .getResultList();
    }

}
