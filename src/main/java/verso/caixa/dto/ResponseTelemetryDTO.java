package verso.caixa.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ResponseTelemetryDTO(
        List<ServiceTelemetryDTO> services,
        PeriodDTO period
) {
}
