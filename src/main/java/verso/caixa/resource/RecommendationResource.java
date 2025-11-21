package verso.caixa.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import verso.caixa.service.ProductRecommendationService;

@Path("/api/v1/recommendation")
@Produces(MediaType.APPLICATION_JSON)
public class RecommendationResource {

    private final ProductRecommendationService recommendationService;

    public RecommendationResource(ProductRecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GET
    @Path("/{profile}")
    public Response getRecommendedProducts(@PathParam("profile") String profile) {
        return recommendationService.getRecommendedProducts(profile);
    }

}
