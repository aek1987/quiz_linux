package dz.quiz.vo.brh;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Geographic classification and map marker entity matching table rendement_classement.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RendementClassementDto {

    private String type;

    private String iconColor;

    private Double latitude;

    private Double longitude;

    private String title;

    private Integer id; // _id references rendement(id)

    private Double value;

    private String unit;

    @Builder.Default
    private Boolean show = true;
}
