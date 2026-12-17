package edu.jxust.assignment.dto;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
@Data
public class SubmissionSubmitRequest {
    @NotNull(message="作业不能为空") private Long assignmentId;
    private String content;
    private String fileUrl;
}
