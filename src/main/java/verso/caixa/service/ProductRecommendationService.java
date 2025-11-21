package verso.caixa.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Response;
import verso.caixa.dto.RecommendedProductDTO;
import verso.caixa.entity.Product;
import verso.caixa.enums.RiskLevel;
import verso.caixa.repository.ProductDAO;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class ProductRecommendationService {

    private final ProductDAO productDAO;

    public ProductRecommendationService(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    public Response getRecommendedProducts(String profile) {
        try {
            List<RecommendedProductDTO> recommendedProducts = recommendProductsByProfile(profile);

            if (recommendedProducts.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\": \"Nenhum produto encontrado para o perfil: " + profile + "\"}")
                        .build();
            }

            return Response.ok(recommendedProducts).build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Perfil inválido: " + profile + "\"}")
                    .build();
        }
    }

    private List<RecommendedProductDTO> recommendProductsByProfile(String profile) {
        List<Product> allProducts = productDAO.listAll();

        return allProducts.stream()
                .filter(product -> isProductSuitableForProfile(product, profile))
                .sorted(getSortingStrategy(profile))
                .map(this::toRecommendedProductDTO)
                .collect(Collectors.toList());
    }

    private boolean isProductSuitableForProfile(Product product, String profile) {
        return switch (profile.toUpperCase()) {
            case "CONSERVADOR" -> isSuitableForConservative(product);
            case "MODERADO" -> isSuitableForModerate(product);
            case "AGRESSIVO" -> isSuitableForAggressive(product);
            default -> throw new IllegalArgumentException("Perfil desconhecido: " + profile);
        };
    }

    private boolean isSuitableForConservative(Product product) {

        return product.getRiskLevel() == RiskLevel.BAIXO;
    }

    private boolean isSuitableForModerate(Product product) {

        return product.getRiskLevel() == RiskLevel.BAIXO ||
                product.getRiskLevel() == RiskLevel.MEDIO;
    }

    private boolean isSuitableForAggressive(Product product) {

        return true;
    }

    private Comparator<Product> getSortingStrategy(String perfil) {
        return switch (perfil.toUpperCase()) {
            case "CONSERVADOR" ->

                    Comparator.comparing(Product::getRiskLevel)
                            .thenComparing(Product::getAnnualProfitability, Comparator.reverseOrder());

            case "MODERADO" ->

                    Comparator.comparing(Product::getAnnualProfitability, Comparator.reverseOrder())
                            .thenComparing(Product::getRiskLevel);

            case "AGRESSIVO" ->

                    Comparator.comparing(Product::getAnnualProfitability, Comparator.reverseOrder())
                            .thenComparing(product -> product.getRiskLevel() == RiskLevel.ALTO ? 0 : 1);

            default -> Comparator.comparing(Product::getAnnualProfitability, Comparator.reverseOrder());
        };
    }

    private RecommendedProductDTO toRecommendedProductDTO(Product product) {
        return new RecommendedProductDTO(
                product.getId(),
                product.getName(),
                product.getType(),
                product.getAnnualProfitability(),
                riskLevelToPortuguese(product.getRiskLevel())
        );
    }

    private String riskLevelToPortuguese(RiskLevel riskLevel) {
        return switch (riskLevel) {
            case BAIXO -> "Baixo";
            case MEDIO -> "Médio";
            case ALTO -> "Alto";
        };
    }

}
