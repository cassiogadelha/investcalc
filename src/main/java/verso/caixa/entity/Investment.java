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
@Table(name = "tb_investment")
public class Investment extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    private BigDecimal investedAmount;
    private Instant investmentDate;
    private Integer termMonths;
    private String status; // ACTIVE, COMPLETED, CANCELLED
    private Instant maturityDate;

    @PrePersist
    protected void onCreate() {
        if (investmentDate == null) {
            investmentDate = Instant.now();
        }
        if (status == null) {
            status = "ACTIVE";
        }
    }
}
