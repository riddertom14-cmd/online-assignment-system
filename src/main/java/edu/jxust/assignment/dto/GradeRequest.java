package edu.jxust.assignment.dto;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class GradeRequest {
    private BigDecimal score;
    private String comment;
    private Boolean returned;
}
