package verso.caixa.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Response;
import verso.caixa.dto.ResponseClientInvestmentsDTO;
import verso.caixa.entity.Client;
import verso.caixa.entity.Investment;
import verso.caixa.repository.ClientDAO;
import verso.caixa.repository.InvestmentDAO;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class ClientInvestmentsService {

    private final ClientDAO clientDAO;
    private final InvestmentDAO investmentDAO;

    public ClientInvestmentsService(ClientDAO clientDAO, InvestmentDAO investmentDAO) {
        this.clientDAO = clientDAO;
        this.investmentDAO = investmentDAO;
    }

    public Response getInvestmentHistory(Long clientId) {
        Client client = clientDAO.findById(clientId);
        if (client == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Cliente não encontrado\"}")
                    .build();
        }

        List<ResponseClientInvestmentsDTO> investmentHistory = getInvestmentsByClient(clientId);

        if (investmentHistory.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Nenhum investimento encontrado para o cliente\"}")
                    .build();
        }

        return Response.ok(investmentHistory).build();
    }

    private List<ResponseClientInvestmentsDTO> getInvestmentsByClient(Long clientId) {
        List<Investment> investments = investmentDAO.find("client.id", clientId).list();

        return investments.stream()
                .sorted(Comparator.comparing(Investment::getInvestmentDate).reversed())
                .map(this::toInvestmentHistoryDTO)
                .collect(Collectors.toList());
    }

    private ResponseClientInvestmentsDTO toInvestmentHistoryDTO(Investment investment) {
        return new ResponseClientInvestmentsDTO(
                investment.getId().toString(),
                getProductType(investment),
                investment.getInvestedAmount(),
                getProductProfitability(investment),
                investment.getInvestmentDate()
        );
    }

    private String getProductType(Investment investment) {
        if (investment.getProduct() != null && investment.getProduct().getType() != null) {
            return formatProductType(investment.getProduct().getType());
        }
        return "Indefinido";
    }

    private String formatProductType(String type) {

        return switch (type) {
            case "CDB" -> "CDB";
            case "LCI_LCA" -> "LCI/LCA";
            case "ACOES" -> "Ações";
            case "FII" -> "Fundos Imobiliários";
            case "TESOURO" -> "Tesouro Direto";
            default -> type;
        };
    }

    private BigDecimal getProductProfitability(Investment investment) {
        if (investment.getProduct() != null && investment.getProduct().getAnnualProfitability() != null) {
            return investment.getProduct().getAnnualProfitability();
        }
        return BigDecimal.ZERO;
    }
}
