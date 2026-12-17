package edu.jxust.assignment.dto;
import edu.jxust.assignment.entity.Course;
import lombok.Data;
import org.springframework.beans.BeanUtils;
import java.math.BigDecimal;
import java.util.List;
@Data
public class CourseVO {
    private Long id; private String name; private String code; private Long teacherId; private String teacherName;
    private BigDecimal credit; private String semester; private String description;
    private List<Long> classIds; private List<String> classNames;
    public static CourseVO from(Course c) { CourseVO vo=new CourseVO(); BeanUtils.copyProperties(c,vo); return vo; }
}
