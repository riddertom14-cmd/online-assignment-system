package edu.jxust.assignment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Data
@TableName("submission")
public class Submission {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long assignmentId;
    private Long studentId;
    private String content;
    private String fileUrl;
    private String status;
    private Integer isLate;
    private BigDecimal score;
    private String comment;
    private Integer version;
    private LocalDateTime submitTime;
    private LocalDateTime gradeTime;
}
