package dz.quiz.vo;

import lombok.Data;

@Data
public class AddressVo {

    private String adresse;
    private VilleVo wilaya;
    private OrgnFlatDTO orgn;
}
