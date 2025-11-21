package verso.caixa.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import verso.caixa.service.ClientInvestmentsService;

@Path("/api/v1/investments")
@Produces(MediaType.APPLICATION_JSON)
public class InvestmentsClientResource {

    private final ClientInvestmentsService clientInvestmentsService;

    public InvestmentsClientResource(ClientInvestmentsService clientInvestmentsService) {
        this.clientInvestmentsService = clientInvestmentsService;
    }

    @GET
    @Path("/{clientId}")
    public Response getInvestmentHistory(@PathParam("clientId") Long clientId) {
        return clientInvestmentsService.getInvestmentHistory(clientId);
    }

}
