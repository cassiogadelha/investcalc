package verso.caixa.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "tb_simulation")
public class Simulation extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    BigDecimal investedValue;
    BigDecimal finalValue;
    int installments;
    Instant simulationDate;
    private BigDecimal effectiveProfitability;

    public Simulation(Client client, Product product, BigDecimal investedValue,
                      BigDecimal finalValue, int installments, BigDecimal effectiveProfitability) {
        this.client = client;
        this.product = product;
        this.investedValue = investedValue;
        this.finalValue = finalValue;
        this.installments = installments;
        this.effectiveProfitability = effectiveProfitability;
        this.simulationDate = Instant.now();
    }

}
