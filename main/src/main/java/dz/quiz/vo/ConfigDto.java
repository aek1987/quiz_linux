package dz.quiz.vo;

import lombok.Data;

@Data
public class ConfigDto { // refactor to tasks

    public static final String PENDING = "PENDING";
    public static final String DONE = "DONE";


    String last_chngr_id;
    Integer id;
    Integer maxId;
    Integer minId;
    String note;
    String stts;
}
