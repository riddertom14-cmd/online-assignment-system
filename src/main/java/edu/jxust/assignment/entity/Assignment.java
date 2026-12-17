package edu.jxust.assignment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("assignment")
public class Assignment {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long courseId;
    private Long classId;
    private String title;
    private String content;
    private LocalDateTime deadline;
    private Integer totalScore;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
