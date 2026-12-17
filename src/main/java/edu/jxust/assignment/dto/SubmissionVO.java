package edu.jxust.assignment.dto;
import edu.jxust.assignment.entity.Submission;
import lombok.Data; import org.springframework.beans.BeanUtils;
import java.math.BigDecimal; import java.time.LocalDateTime;
@Data
public class SubmissionVO {
    private Long id; private Long assignmentId; private String assignmentTitle; private Long studentId;
    private String studentName; private String username; private String content; private String fileUrl;
    private String status; private Integer isLate; private BigDecimal score; private String comment;
    private Integer version; private LocalDateTime submitTime; private LocalDateTime gradeTime;
    public static SubmissionVO from(Submission s){SubmissionVO v=new SubmissionVO(); BeanUtils.copyProperties(s,v); return v;}
}
