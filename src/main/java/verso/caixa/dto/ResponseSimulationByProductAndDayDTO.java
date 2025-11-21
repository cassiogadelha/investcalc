package verso.caixa.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public record ResponseSimulationByProductAndDayDTO(
        String product,
        LocalDate date,
        Long simulationsQuantity,
        BigDecimal finalValueAvg
) {

    public ResponseSimulationByProductAndDayDTO(String product, LocalDate date,
                                                Long simulationsQuantity, Double finalValueAvg) {
        this(product, date, simulationsQuantity,
                finalValueAvg != null ?
                        BigDecimal.valueOf(finalValueAvg).setScale(2, RoundingMode.HALF_UP) :
                        BigDecimal.ZERO);
    }
}
