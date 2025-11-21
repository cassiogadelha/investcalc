package verso.caixa.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import verso.caixa.service.TelemetryService;

import java.time.LocalDate;

@Path("/api/v1/telemetry")
@Produces(MediaType.APPLICATION_JSON)
public class TelemetryResource {

    private final TelemetryService telemetryService;

    public TelemetryResource(TelemetryService telemetryService) {
        this.telemetryService = telemetryService;
    }

    @GET
    public Response getTelemetry(
            @QueryParam("start") String start,
            @QueryParam("end") String end) {

        try {
            LocalDate startDate = start != null ? LocalDate.parse(start) : LocalDate.now().minusDays(30);
            LocalDate endDate = end != null ? LocalDate.parse(end) : LocalDate.now();

            var telemetryData = telemetryService.getTelemetryData(startDate, endDate);
            return Response.ok(telemetryData).build();

        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Datas inválidas\"}")
                    .build();
        }
    }
}
