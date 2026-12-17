package edu.jxust.assignment.dto;
import edu.jxust.assignment.entity.SysUser;
import lombok.Data;
import org.springframework.beans.BeanUtils;
import java.time.LocalDateTime;
@Data
public class UserVO {
    private Long id; private String username; private String realName; private String role;
    private Long classId; private String className; private String phone; private String email;
    private Integer status; private LocalDateTime createTime;
    public static UserVO from(SysUser user) {
        UserVO vo = new UserVO(); BeanUtils.copyProperties(user, vo); return vo;
    }
}
