package verso.caixa.dto;

public record RiskProfileResponseDTO(
        Long clientId,
        String perfil,
        Integer score,
        String description
) {
}
