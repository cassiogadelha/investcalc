package verso.caixa.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import verso.caixa.entity.Investment;

@ApplicationScoped
public class InvestmentDAO implements PanacheRepository<Investment> {
}
