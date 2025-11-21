package verso.caixa.dto;

public record ServiceTelemetryDTO(
        String name,
        Long callsQuantity,
        Double responseTimeAVGms
) {}
