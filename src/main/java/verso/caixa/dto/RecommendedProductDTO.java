package verso.caixa.dto;

import java.math.BigDecimal;

public record RecommendedProductDTO(
        Long id,
        String nome,
        String tipo,
        BigDecimal rentabilidade,
        String risco
) {
}
