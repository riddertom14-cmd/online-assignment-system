package edu.jxust.assignment.dto;
import edu.jxust.assignment.entity.ClassInfo;
import lombok.Data;
import org.springframework.beans.BeanUtils;
@Data
public class ClassVO {
    private Long id; private String name; private Long majorId; private String majorName; private Integer grade;
    public static ClassVO from(ClassInfo c) { ClassVO vo=new ClassVO(); BeanUtils.copyProperties(c,vo); return vo; }
}
