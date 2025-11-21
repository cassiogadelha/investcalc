package verso.caixa.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import verso.caixa.service.RiskProfileService;

@Path("/api/v1/risk-profile")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class RiskProfileResource {

    private final RiskProfileService riskProfileService;

    public RiskProfileResource(RiskProfileService riskProfileService) {
        this.riskProfileService = riskProfileService;
    }

    @GET
    @Path("/{clienteId}")
    public Response getRiskProfile(@PathParam("clienteId") Long clienteId) {
        return riskProfileService.getRiskProfile(clienteId);
    }
}
