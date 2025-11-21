package verso.caixa.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import verso.caixa.dto.RequestInvestmentSimulationDTO;
import verso.caixa.service.InvestmentService;

@Path("/api/v1/simulation")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class InvestmentResource {

    private final InvestmentService investmentService;

    public InvestmentResource(InvestmentService investmentService) {
        this.investmentService = investmentService;
    }

    @POST
    public Response CreateInvestmentSimulation(RequestInvestmentSimulationDTO dto) {

        return investmentService.getInvestmentSimulation(dto);

    }

    @GET
    public Response GetAllSimulations() {

        return investmentService.getAllSimulationsList();

    }

    @GET
    @Path("/by-product-day")
    public Response getSimulationsByProductAndDay() {
        return investmentService.getSimulationsByProductAndDay();
    }
}
