package verso.caixa.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ResponseClientInvestmentsDTO(
        String id,
        String tipo,
        BigDecimal valor,
        BigDecimal rentabilidade,
        Instant data
) {
}
