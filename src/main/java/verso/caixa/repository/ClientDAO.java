package verso.caixa.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import verso.caixa.entity.Client;

@ApplicationScoped
public class ClientDAO implements PanacheRepository<Client> {
}
