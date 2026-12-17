package edu.jxust.assignment.dto;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
@Data
public class UserSaveRequest {
    @NotBlank(message = "用户名不能为空") private String username;
    private String password;
    @NotBlank(message = "真实姓名不能为空") private String realName;
    @NotBlank(message = "角色不能为空") private String role;
    private Long classId;
    private String phone;
    private String email;
    private Integer status;
}
