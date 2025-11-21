package verso.caixa.dto;

import verso.caixa.entity.Client;
import verso.caixa.entity.Simulation;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ResponseSimulationListDTO(
        UUID id,
        Client client,
        String product,
        BigDecimal investedValue,
        BigDecimal finalValue,
        int installments,
        Instant simulationDate
) {

    public static ResponseSimulationListDTO fromSimulation(Simulation simulation) {
        return new ResponseSimulationListDTO(
                simulation.getId(),
                simulation.getClient(),
                simulation.getProduct().getName(),
                simulation.getInvestedValue(),
                simulation.getFinalValue(),
                simulation.getInstallments(),
                simulation.getSimulationDate()
        );
    }
}
