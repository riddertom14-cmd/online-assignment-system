package edu.jxust.assignment.service;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import edu.jxust.assignment.common.UserContext;
import edu.jxust.assignment.dto.StatisticsVO;
import edu.jxust.assignment.entity.*;
import edu.jxust.assignment.mapper.*;
import org.springframework.stereotype.Service;
import java.math.*; import java.util.*;
@Service
public class StatisticsService {
    private final CourseMapper courseMapper; private final AssignmentMapper assignmentMapper;
    private final SubmissionMapper submissionMapper; private final SysUserMapper userMapper;
    public StatisticsService(CourseMapper c,AssignmentMapper a,SubmissionMapper s,SysUserMapper u){courseMapper=c;assignmentMapper=a;submissionMapper=s;userMapper=u;}
    public StatisticsVO overview(){
        StatisticsVO vo=new StatisticsVO();
        String role=UserContext.getRole();
        List<Course> courses;
        if("TEACHER".equals(role)) courses=courseMapper.selectList(new LambdaQueryWrapper<Course>().eq(Course::getTeacherId,UserContext.getUserId()));
        else courses=courseMapper.selectList(null);
        List<Long> courseIds=courses.stream().map(Course::getId).toList();
        List<Assignment> assignments=courseIds.isEmpty()?List.of():assignmentMapper.selectList(new LambdaQueryWrapper<Assignment>().in(Assignment::getCourseId,courseIds));
        List<Long> assignmentIds=assignments.stream().map(Assignment::getId).toList();
        List<Submission> submissions=assignmentIds.isEmpty()?List.of():submissionMapper.selectList(new LambdaQueryWrapper<Submission>().in(Submission::getAssignmentId,assignmentIds));
        if("STUDENT".equals(role)) submissions=submissions.stream().filter(s->s.getStudentId().equals(UserContext.getUserId())).toList();
        List<Submission> graded=submissions.stream().filter(s->"GRADED".equals(s.getStatus())&&s.getScore()!=null).toList();
        vo.setCourseCount((long)courses.size()); vo.setAssignmentCount((long)assignments.size());
        vo.setSubmissionCount((long)submissions.size()); vo.setGradedCount((long)graded.size());
        vo.setStudentCount(userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getRole,"STUDENT")));
        if(!graded.isEmpty()){
            BigDecimal sum=graded.stream().map(Submission::getScore).reduce(BigDecimal.ZERO,BigDecimal::add);
            vo.setAverageScore(sum.divide(BigDecimal.valueOf(graded.size()),1,RoundingMode.HALF_UP));
            vo.setMaxScore(graded.stream().map(Submission::getScore).max(BigDecimal::compareTo).orElse(null));
            vo.setMinScore(graded.stream().map(Submission::getScore).min(BigDecimal::compareTo).orElse(null));
            long pass=graded.stream().filter(s->s.getScore().compareTo(BigDecimal.valueOf(60))>=0).count();
            vo.setPassRate(Math.round(pass*1000.0/graded.size())/10.0);
        }
        long expected=assignments.stream().mapToLong(a->userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getClassId,a.getClassId()).eq(SysUser::getRole,"STUDENT"))).sum();
        vo.setSubmitRate(expected==0?0:Math.round(submissions.size()*1000.0/expected)/10.0);
        return vo;
    }
}
