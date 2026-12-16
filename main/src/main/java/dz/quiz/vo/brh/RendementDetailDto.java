package dz.quiz.vo.brh;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Normalized product detail record matching table rendement_d.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RendementDetailDto {

    private Long id;

    private Integer rendementId;

    private String productType;

    private Double quantity;

    private String unit;

    private String details;
}
