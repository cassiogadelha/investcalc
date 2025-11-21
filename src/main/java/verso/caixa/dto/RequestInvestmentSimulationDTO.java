package verso.caixa.dto;

import java.math.BigDecimal;

public record RequestInvestmentSimulationDTO(
        long clientId,
        BigDecimal value,
        int installments,
        String productType
) {
}
