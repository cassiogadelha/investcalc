package verso.caixa.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;
import lombok.Getter;
import verso.caixa.dto.ClientBehaviorDTO;
import verso.caixa.dto.RiskProfileResponseDTO;
import verso.caixa.entity.Client;
import verso.caixa.entity.Investment;
import verso.caixa.entity.Simulation;
import verso.caixa.enums.RiskLevel;
import verso.caixa.interceptor.MeasureExecutionTime;
import verso.caixa.repository.ClientDAO;
import verso.caixa.repository.InvestmentDAO;
import verso.caixa.repository.SimulationDAO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

@ApplicationScoped
public class RiskProfileService {
    private final ClientDAO clientDAO;
    private final SimulationDAO simulationDAO;
    private final InvestmentDAO investmentDAO;

    public RiskProfileService(ClientDAO clientDAO, SimulationDAO simulationDAO,
                              InvestmentDAO investmentDAO) {
        this.clientDAO = clientDAO;
        this.simulationDAO = simulationDAO;
        this.investmentDAO = investmentDAO;
    }

    @MeasureExecutionTime
    @Transactional
    public Response getRiskProfile(Long clientId) {
        Client client = clientDAO.findById(clientId);
        if (client == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Cliente não encontrado\"}")
                    .build();
        }

        ClientBehaviorDTO behavior = analyzeClientBehavior(clientId);
        RiskProfileResult riskProfile = calculateRiskProfile(behavior);

        RiskProfileResponseDTO response = new RiskProfileResponseDTO(
                clientId,
                riskProfile.getProfile(),
                riskProfile.getScore(),
                riskProfile.getDescription()
        );

        return Response.ok(response).build();
    }

    private ClientBehaviorDTO analyzeClientBehavior(Long clientId) {

        List<Simulation> simulations = simulationDAO.find("client.id", clientId).list();
        List<Investment> investments = investmentDAO.find("client.id", clientId).list();

        int totalSimulations = simulations.size();
        int totalInvestments = investments.size();

        BigDecimal totalInvestedAmount = investments.stream()
                .map(Investment::getInvestedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);


        double averageTerm = investments.stream()
                .mapToDouble(inv -> calculateTermInMonths(inv))
                .average()
                .orElse(0.0);


        long highRiskInvestments = investments.stream()
                .filter(inv -> inv.getProduct().getRiskLevel() == RiskLevel.ALTO)
                .count();
        double riskRatio = totalInvestments > 0 ? (double) highRiskInvestments / totalInvestments : 0.0;

        int simulationFrequency = calculateSimulationFrequency(simulations);

        BigDecimal averageInvestment = totalInvestments > 0 ?
                totalInvestedAmount.divide(BigDecimal.valueOf(totalInvestments), 2, RoundingMode.HALF_UP) :
                BigDecimal.ZERO;

        return new ClientBehaviorDTO(
                clientId,
                totalSimulations,
                totalInvestments,
                totalInvestedAmount,
                averageTerm,
                riskRatio,
                simulationFrequency,
                averageInvestment
        );
    }

    private RiskProfileResult calculateRiskProfile(ClientBehaviorDTO behavior) {
        int score = 0;

        if (behavior.totalInvestments() >= 3) score += 25;
        else if (behavior.totalInvestments() >= 2) score += 20;
        else if (behavior.totalInvestments() >= 1) score += 5;

        if (behavior.simulationFrequency() >= 3) score += 25;
        else if (behavior.simulationFrequency() >= 2) score += 15;
        else if (behavior.simulationFrequency() >= 1) score += 5;

        if (behavior.averageInvestmentTerm() >= 18) score += 30;
        else if (behavior.averageInvestmentTerm() >= 12) score += 20;
        else if (behavior.averageInvestmentTerm() >= 6) score += 10;

        if (behavior.riskProductRatio() >= 0.6) score += 25;
        else if (behavior.riskProductRatio() >= 0.3) score += 15;
        else score += 5;

        return determineProfileFromScore(score);
    }

    private RiskProfileResult determineProfileFromScore(int score) {
        if (score >= 80) {
            return new RiskProfileResult("Agressivo", score,
                    "Busca por alta rentabilidade, maior tolerância ao risco");
        } else if (score >= 50) {
            return new RiskProfileResult("Moderado", score,
                    "Perfil equilibrado entre segurança e rentabilidade");
        } else {
            return new RiskProfileResult("Conservador", score,
                    "Foco em segurança e liquidez, baixa tolerância ao risco");
        }
    }

    private double calculateTermInMonths(Investment investment) {
        if (investment.getTermMonths() != null) {
            return investment.getTermMonths().doubleValue();
        }
        return 12.0;
    }

    private int calculateSimulationFrequency(List<Simulation> simulations) {
        if (simulations.isEmpty()) return 0;

        LocalDateTime oldest = simulations.stream()
                .map(simulation -> LocalDateTime.ofInstant(simulation.getSimulationDate(), ZoneId.systemDefault()))
                .min(LocalDateTime::compareTo)
                .orElse(LocalDateTime.now());

        long months = ChronoUnit.MONTHS.between(oldest, LocalDateTime.now());
        return months > 0 ? (int) (simulations.size() / months) : simulations.size();
    }

    @Getter
    private static class RiskProfileResult {
        private final String profile;
        private final int score;
        private final String description;

        public RiskProfileResult(String profile, int score, String description) {
            this.profile = profile;
            this.score = score;
            this.description = description;
        }

    }
}
