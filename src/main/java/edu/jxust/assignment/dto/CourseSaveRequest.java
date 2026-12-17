package edu.jxust.assignment.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
@Data
public class CourseSaveRequest {
    @NotBlank(message = "课程名称不能为空") private String name;
    @NotBlank(message = "课程代码不能为空") private String code;
    @NotNull(message = "授课教师不能为空") private Long teacherId;
    private BigDecimal credit;
    @NotBlank(message = "学期不能为空") private String semester;
    private String description;
    private List<Long> classIds;
}
