package edu.jxust.assignment.service;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.jxust.assignment.common.*;
import edu.jxust.assignment.dto.*;
import edu.jxust.assignment.entity.*;
import edu.jxust.assignment.mapper.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal; import java.time.LocalDateTime; import java.util.*;
@Service
public class SubmissionService {
    private final SubmissionMapper submissionMapper; private final AssignmentMapper assignmentMapper;
    private final SysUserMapper userMapper; private final CourseMapper courseMapper;
    public SubmissionService(SubmissionMapper s,AssignmentMapper a,SysUserMapper u,CourseMapper c){submissionMapper=s;assignmentMapper=a;userMapper=u;courseMapper=c;}
    @Transactional
    public void submit(SubmissionSubmitRequest r){
        RoleChecker.requireStudent();
        if((r.getContent()==null||r.getContent().isBlank())&&(r.getFileUrl()==null||r.getFileUrl().isBlank()))
            throw new BusinessException("提交内容和附件链接不能同时为空");
        Assignment a=assignmentMapper.selectById(r.getAssignmentId());
        if(a==null) throw new BusinessException("作业不存在");
        SysUser me=userMapper.selectById(UserContext.getUserId());
        if(!a.getClassId().equals(me.getClassId())) throw new BusinessException(403,"无权限：这不是你所在班级的作业");
        Submission s=submissionMapper.selectOne(new LambdaQueryWrapper<Submission>().eq(Submission::getAssignmentId,a.getId()).eq(Submission::getStudentId,me.getId()));
        boolean late=LocalDateTime.now().isAfter(a.getDeadline());
        if(s==null){
            s=new Submission(); s.setAssignmentId(a.getId()); s.setStudentId(me.getId()); s.setVersion(1);
            s.setContent(r.getContent()); s.setFileUrl(r.getFileUrl()); s.setStatus("SUBMITTED"); s.setIsLate(late?1:0);
            s.setSubmitTime(LocalDateTime.now()); submissionMapper.insert(s);
        } else {
            if("GRADED".equals(s.getStatus())) throw new BusinessException("作业已批改，不能重新提交");
            s.setContent(r.getContent()); s.setFileUrl(r.getFileUrl()); s.setStatus("SUBMITTED");
            s.setIsLate(late?1:0); s.setScore(null); s.setComment(null); s.setGradeTime(null);
            s.setVersion(s.getVersion()==null?2:s.getVersion()+1); s.setSubmitTime(LocalDateTime.now());
            submissionMapper.updateById(s);
        }
    }
    public PageResult<SubmissionVO> page(long page,long size,Long assignmentId,String status){
        LambdaQueryWrapper<Submission> w=new LambdaQueryWrapper<>();
        String role=UserContext.getRole();
        if("STUDENT".equals(role)) w.eq(Submission::getStudentId,UserContext.getUserId());
        else if("TEACHER".equals(role)){
            List<Long> courseIds=courseMapper.selectList(new LambdaQueryWrapper<Course>().eq(Course::getTeacherId,UserContext.getUserId())).stream().map(Course::getId).toList();
            if(courseIds.isEmpty()) return new PageResult<>(List.of(),0,page,size);
            List<Long> assignmentIds=assignmentMapper.selectList(new LambdaQueryWrapper<Assignment>().in(Assignment::getCourseId,courseIds)).stream().map(Assignment::getId).toList();
            if(assignmentIds.isEmpty()) return new PageResult<>(List.of(),0,page,size);
            w.in(Submission::getAssignmentId,assignmentIds);
        }
        if(assignmentId!=null) w.eq(Submission::getAssignmentId,assignmentId);
        if(status!=null&&!status.isBlank()) w.eq(Submission::getStatus,status);
        Page<Submission> p=submissionMapper.selectPage(new Page<>(page,size),w.orderByDesc(Submission::getSubmitTime));
        return new PageResult<>(p.getRecords().stream().map(this::toVO).toList(),p.getTotal(),p.getCurrent(),p.getSize());
    }
    public List<UserVO> unsubmitted(Long assignmentId){
        Assignment a=assignmentMapper.selectById(assignmentId);
        if(a==null) throw new BusinessException("作业不存在");
        checkTeacherOwns(a);
        List<Long> submitted=submissionMapper.selectList(new LambdaQueryWrapper<Submission>().eq(Submission::getAssignmentId,assignmentId)).stream().map(Submission::getStudentId).toList();
        LambdaQueryWrapper<SysUser> w=new LambdaQueryWrapper<SysUser>().eq(SysUser::getClassId,a.getClassId()).eq(SysUser::getRole,"STUDENT");
        if(!submitted.isEmpty()) w.notIn(SysUser::getId,submitted);
        return userMapper.selectList(w).stream().map(UserVO::from).toList();
    }
    @Transactional
    public void grade(Long id,GradeRequest r){
        RoleChecker.requireTeacherOrAdmin();
        Submission s=submissionMapper.selectById(id);
        if(s==null) throw new BusinessException("提交记录不存在");
        Assignment a=assignmentMapper.selectById(s.getAssignmentId());
        checkTeacherOwns(a);
        if(Boolean.TRUE.equals(r.getReturned())){
            s.setStatus("RETURNED"); s.setScore(null);
        } else {
            if(r.getScore()==null) throw new BusinessException("请填写分数");
            if(r.getScore().compareTo(BigDecimal.ZERO)<0||r.getScore().compareTo(BigDecimal.valueOf(a.getTotalScore()))>0)
                throw new BusinessException("分数必须在 0 到 "+a.getTotalScore()+" 之间");
            s.setStatus("GRADED"); s.setScore(r.getScore());
        }
        s.setComment(r.getComment()); s.setGradeTime(LocalDateTime.now());
        submissionMapper.updateById(s);
    }
    private void checkTeacherOwns(Assignment a){
        if("ADMIN".equals(UserContext.getRole())) return;
        Course c=courseMapper.selectById(a.getCourseId());
        if(c==null||!UserContext.getUserId().equals(c.getTeacherId())) throw new BusinessException(403,"无权限：只能批改自己课程的作业");
    }
    private SubmissionVO toVO(Submission s){
        SubmissionVO vo=SubmissionVO.from(s);
        SysUser u=userMapper.selectById(s.getStudentId());
        if(u!=null){vo.setStudentName(u.getRealName()); vo.setUsername(u.getUsername());}
        Assignment a=assignmentMapper.selectById(s.getAssignmentId());
        vo.setAssignmentTitle(a==null?null:a.getTitle());
        return vo;
    }
}
