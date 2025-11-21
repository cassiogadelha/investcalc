package verso.caixa.dto;

import java.math.BigDecimal;

public record ClientBehaviorDTO(
        Long clientId,
        Integer totalSimulations,
        Integer totalInvestments,
        BigDecimal totalInvestedAmount,
        Double averageInvestmentTerm,
        Double riskProductRatio,
        Integer simulationFrequency,
        BigDecimal averageInvestmentValue
) {
}
