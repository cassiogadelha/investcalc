package verso.caixa.dto;

import verso.caixa.entity.Product;
import verso.caixa.entity.Simulation;

import java.math.BigDecimal;
import java.time.Instant;

public record ResponseSimulationDTO(
        Product product,
        SimulationResultDTO simulationResultDTO,
        Instant simulationDate
) {

    public static ResponseSimulationDTO fromSimulation(Simulation simulation) {
        return new ResponseSimulationDTO(
                simulation.getProduct(),
                new SimulationResultDTO(
                        simulation.getFinalValue(),
                        simulation.getEffectiveProfitability(),
                        simulation.getInstallments()
                ),
                simulation.getSimulationDate()
        );
    }

}

record SimulationResultDTO(
        BigDecimal finalValue,
        BigDecimal effectiveProfitability,
        int installments
) {}
