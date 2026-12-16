package dz.quiz.vo.brh;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Collaboration breakdown record matching table collabortors.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CollaboratorsDto {

    private Integer id; // references rendement(id) via _id

    private Integer douaneSeule;

    private Integer douaneDouane;

    private Integer gn;

    private Integer anp;

    private Integer dgsn;

    private Integer ctri;

    private Integer ggf;

    private Integer commerce;

    private Integer forestier;

    private Integer gardrecode;

    private Integer collaborationNbr;
}
