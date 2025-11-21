package verso.caixa.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import verso.caixa.entity.Product;

import java.util.List;

@ApplicationScoped
public class ProductDAO implements PanacheRepository<Product> {

    public List<Product> findByType(String productType) {
        return list("type", productType);
    }

    public Product findFirstByType(String productType) {
        return find("type", productType).firstResult();
    }
}
