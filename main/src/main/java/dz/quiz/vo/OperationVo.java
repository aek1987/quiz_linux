package dz.quiz.vo;


import lombok.Data;

import java.util.List;

@Data
public class OperationVo {

    private Long id;

    private String dr;
    private String idd;
    private String brigade;
    private String allBrigades;

    private String wilaya;

    private String collaboration;     // collaboration
    private String toponymie;

    private Long armesU;
    private String typeArmes;
    private Long munU;

    private Long equipSensM;
    private Long equipSensU;

    private Double kifKg;
    private Double cocKg;
    private Double psyCompr;
    private String descProd;

    private Long cigU;
    private Double tabKg;
    private Double alcL;
    private Double carbL;
    private Double alimKg;
    private Double alimL;
    private String type;
    private String title;
    private String color;

    private String equipSensInfo;

    private String periode;

    private String latitude;
    private String longitude;

    private String colaborators;

    private Long operationCount;

    private Double valMarchandisesSaisiesDa;
    private Double amendesEncouruesDa;

    private Double quantite;              // if coming from total_affaires
    private String unite;

//    private String dateString;
//    private String time;

//    private String agent;                 // from orgn_cd

//    private OrgnFlatDTO orgn;             // optional
//    private List<MarchandiseVo> marchandies;
    private List<TrajetVo> path;
}

