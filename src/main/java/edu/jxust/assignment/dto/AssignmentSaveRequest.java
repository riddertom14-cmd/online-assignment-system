package edu.jxust.assignment.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDateTime;
@Data
public class AssignmentSaveRequest {
    @NotNull(message="课程不能为空") private Long courseId;
    @NotNull(message="班级不能为空") private Long classId;
    @NotBlank(message="作业标题不能为空") private String title;
    @NotBlank(message="作业要求不能为空") private String content;
    @NotNull(message="截止时间不能为空") private LocalDateTime deadline;
    private Integer totalScore;
    private String status;
}
