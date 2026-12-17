package edu.jxust.assignment.dto;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class StatisticsVO {
    private Long courseCount; private Long assignmentCount; private Long submissionCount; private Long gradedCount;
    private Long studentCount; private BigDecimal averageScore; private BigDecimal maxScore; private BigDecimal minScore;
    private Double submitRate; private Double passRate;
}
