package edu.jxust.assignment.dto;
import edu.jxust.assignment.entity.Assignment;
import lombok.Data; import org.springframework.beans.BeanUtils;
import java.time.LocalDateTime;
@Data
public class AssignmentVO {
    private Long id; private Long courseId; private String courseName; private Long classId; private String className;
    private String title; private String content; private LocalDateTime deadline; private Integer totalScore; private String status;
    private LocalDateTime createTime; private Long submittedCount; private Long totalStudents; private String myStatus; private java.math.BigDecimal myScore;
    public static AssignmentVO from(Assignment a){AssignmentVO v=new AssignmentVO(); BeanUtils.copyProperties(a,v); return v;}
}
