package dz.quiz.vo.brh;

import lombok.Data;

import java.util.List;

@Data
public class RendementDto {

    // =========================================================
    // Core administrative & temporal fields
    // =========================================================

    private Integer id;
    private Integer mois;
    private Integer annee;

    private String dr;
    private String idd;
    private String brigade;
    private String wilaya;

    private String toponymie;

    private String date;
    private String heure;

    private String isDay;
    private String unilaterale;
    private Integer wilayaCode;

    private String frstRgtrDttm;
    private String frstRgtrId;

    private String lastChngDttm;
    private String lastChngrId;

    // =========================================================
    // Collaboration
    // =========================================================

    private String collaboration;
    private String colaborators;
    private Integer collabNbr;
    private List<String> collaborateurs;

    // =========================================================
    // Operational context
    // =========================================================

    private String saisieType;
    private String moisTxt;
    private String allBrigades;
    private String allBrigade;
    private Integer operationCount;
    private Integer totalAffairesCx;
    private String modeOperations;
    private Integer nombreContrevenants;

    // Coordinates (persisted in rendement_classement)
    private Double latitude;
    private Double longitude;
    private String iconColor;

    // =========================================================
    // Focused products (matching new rendement schema)
    // =========================================================

    private Double kifKg;
    private Double kifVal;

    private Double cocKg;
    private Double cocVal;

    private Integer psyCompr;
    private Double psyVal;

    private Integer cigU;
    private Double cigVal;

    private Double tabKg;
    private Double tabVal;

    private Double alcL;
    private Double alcVal;

    private Double carbL;
    private Double carbVal;

    private Integer munU=0;
    private Integer munVal=0;

    private Integer equipSensU=0;

    private Double alimKg;
    private Double alimL;

    private Integer armesU=0;
    private Integer armesVal=0;

    // =========================================================
    // Financial values
    // =========================================================

    private Double valMarchDa;
    private Double amendesEncouruesDa;

    // =========================================================
    // Legacy / optional descriptive fields
    // =========================================================

    private String typeArmes;
    private String descProd;
    private String equipSensInfo;

    // =========================================================
    // Normalized relational records (rendement_d, collabortors,
    // rendement_classement)
    // =========================================================

    private List<RendementDetailDto> details;
    private CollaboratorsDto collaboratorsInfo;
    private List<RendementClassementDto> classements;

    // =========================================================
    // Field aliases and helpers
    // =========================================================

    public String getToponymie() {
        return toponymie;
    }

    public String getAllBrigade() {
        if (allBrigade != null && !allBrigade.isBlank())
            return allBrigade;
        return brigade;
    }

    public Double getEquipSens() {

        return equipSensU > 0 ? equipSensU : 0d;
    }
}
