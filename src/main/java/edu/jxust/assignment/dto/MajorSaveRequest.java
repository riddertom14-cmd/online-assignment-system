package edu.jxust.assignment.dto;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
@Data
public class MajorSaveRequest {
    @NotBlank(message = "专业名称不能为空") private String name;
    @NotBlank(message = "专业代码不能为空") private String code;
}
