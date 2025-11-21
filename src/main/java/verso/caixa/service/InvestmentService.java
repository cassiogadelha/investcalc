package verso.caixa.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;
import verso.caixa.dto.RequestInvestmentSimulationDTO;
import verso.caixa.dto.ResponseSimulationByProductAndDayDTO;
import verso.caixa.dto.ResponseSimulationDTO;
import verso.caixa.dto.ResponseSimulationListDTO;
import verso.caixa.entity.Client;
import verso.caixa.entity.Product;
import verso.caixa.entity.Simulation;
import verso.caixa.interceptor.MeasureExecutionTime;
import verso.caixa.repository.ClientDAO;
import verso.caixa.repository.ProductDAO;
import verso.caixa.repository.SimulationDAO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@ApplicationScoped
public class InvestmentService {

    private final ProductDAO productDAO;
    private final SimulationDAO simulationDAO;
    private final ClientDAO clientDAO;

    public InvestmentService(ProductDAO productDAO, SimulationDAO simulationDAO, ClientDAO clientDAO) {
        this.productDAO = productDAO;
        this.simulationDAO = simulationDAO;
        this.clientDAO = clientDAO;
    }

    @Transactional
    @MeasureExecutionTime
    public Response getInvestmentSimulation(RequestInvestmentSimulationDTO dto) {

        Product product = productDAO.findFirstByType(dto.productType());

        if (product == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        Client client = clientDAO.findById(dto.clientId());

        if (client == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        Simulation simulation = new Simulation(
            client,
            product,
            dto.value(),
            getFinalValue(dto, product).setScale(2, RoundingMode.HALF_UP),
            dto.installments(),
            product.getAnnualProfitability()

        );

        simulation.persist();

        ResponseSimulationDTO responseSimulationDTO = ResponseSimulationDTO.fromSimulation(simulation);

        return Response.ok(responseSimulationDTO).build();
    }

    public Response getAllSimulationsList() {

        List<Simulation> simulationList = simulationDAO.listAll();
        List<ResponseSimulationListDTO> responseSimulationListDTO = simulationList.stream()
                .map(ResponseSimulationListDTO::fromSimulation)
                .toList();

        return Response.ok(responseSimulationListDTO).build();

    }

    public Response getSimulationsByProductAndDay() {
        try {
            List<ResponseSimulationByProductAndDayDTO> result = simulationDAO.findSimulationsByProductAndDay();
            return Response.ok(result).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Erro ao buscar estatísticas: " + e.getMessage() + "\"}")
                    .build();
        }
    }

    private BigDecimal getFinalValue(RequestInvestmentSimulationDTO dto, Product product) {

        BigDecimal monthlyProfitability = product.getAnnualProfitability().divide(BigDecimal.valueOf(12.0), 5, RoundingMode.HALF_UP);

        BigDecimal profitability =  monthlyProfitability.multiply(BigDecimal.valueOf(dto.installments())).multiply(dto.value());

        return dto.value().add(profitability);
    }
}
