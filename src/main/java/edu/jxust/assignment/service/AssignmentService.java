package edu.jxust.assignment.service;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.jxust.assignment.common.*;
import edu.jxust.assignment.dto.*;
import edu.jxust.assignment.entity.*;
import edu.jxust.assignment.mapper.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime; import java.util.*;
@Service
public class AssignmentService {
    private final AssignmentMapper assignmentMapper; private final CourseMapper courseMapper;
    private final ClassInfoMapper classMapper; private final CourseClassMapper courseClassMapper;
    private final SubmissionMapper submissionMapper; private final SysUserMapper userMapper;
    public AssignmentService(AssignmentMapper a,CourseMapper c,ClassInfoMapper cl,CourseClassMapper cc,SubmissionMapper s,SysUserMapper u){
        assignmentMapper=a;courseMapper=c;classMapper=cl;courseClassMapper=cc;submissionMapper=s;userMapper=u;}
    public PageResult<AssignmentVO> page(long page,long size,String keyword,Long courseId){
        LambdaQueryWrapper<Assignment> w=new LambdaQueryWrapper<>();
        String role=UserContext.getRole();
        if("TEACHER".equals(role)){
            List<Long> ids=courseMapper.selectList(new LambdaQueryWrapper<Course>().eq(Course::getTeacherId,UserContext.getUserId())).stream().map(Course::getId).toList();
            if(ids.isEmpty()) return new PageResult<>(List.of(),0,page,size);
            w.in(Assignment::getCourseId,ids);
        } else if("STUDENT".equals(role)){
            SysUser me=userMapper.selectById(UserContext.getUserId());
            w.eq(Assignment::getClassId,me.getClassId()).eq(Assignment::getStatus,"PUBLISHED");
        }
        if(keyword!=null&&!keyword.isBlank()) w.like(Assignment::getTitle,keyword);
        if(courseId!=null) w.eq(Assignment::getCourseId,courseId);
        Page<Assignment> p=assignmentMapper.selectPage(new Page<>(page,size),w.orderByDesc(Assignment::getCreateTime));
        return new PageResult<>(p.getRecords().stream().map(this::toVO).toList(),p.getTotal(),p.getCurrent(),p.getSize());
    }
    public Assignment getById(Long id){Assignment a=assignmentMapper.selectById(id); if(a==null) throw new BusinessException("作业不存在"); return a;}
    public AssignmentVO detail(Long id){return toVO(getById(id));}
    public void create(AssignmentSaveRequest r){
        RoleChecker.requireTeacherOrAdmin(); checkCourseClass(r);
        Assignment a=new Assignment(); copy(r,a); assignmentMapper.insert(a);
    }
    public void update(Long id,AssignmentSaveRequest r){
        Assignment a=getById(id); checkOwner(a); checkCourseClass(r); copy(r,a); assignmentMapper.updateById(a);
    }
    @Transactional
    public void delete(Long id){
        Assignment a=getById(id); checkOwner(a);
        submissionMapper.delete(new LambdaQueryWrapper<Submission>().eq(Submission::getAssignmentId,id));
        assignmentMapper.deleteById(id);
    }
    public void checkOwner(Assignment a){
        if("ADMIN".equals(UserContext.getRole())) return;
        Course c=courseMapper.selectById(a.getCourseId());
        if(c==null||!UserContext.getUserId().equals(c.getTeacherId())) throw new BusinessException(403,"无权限：只能操作自己课程的作业");
    }
    private void checkCourseClass(AssignmentSaveRequest r){
        Course c=courseMapper.selectById(r.getCourseId());
        if(c==null) throw new BusinessException("课程不存在");
        if("TEACHER".equals(UserContext.getRole())&&!UserContext.getUserId().equals(c.getTeacherId()))
            throw new BusinessException(403,"无权限：只能为自己授课的课程发布作业");
        if(classMapper.selectById(r.getClassId())==null) throw new BusinessException("班级不存在");
        Long n=courseClassMapper.selectCount(new LambdaQueryWrapper<CourseClass>().eq(CourseClass::getCourseId,r.getCourseId()).eq(CourseClass::getClassId,r.getClassId()));
        if(n==0) throw new BusinessException("该班级未选修这门课程");
    }
    private void copy(AssignmentSaveRequest r,Assignment a){
        a.setCourseId(r.getCourseId());a.setClassId(r.getClassId());a.setTitle(r.getTitle());a.setContent(r.getContent());
        a.setDeadline(r.getDeadline());a.setTotalScore(r.getTotalScore()==null?100:r.getTotalScore());
        a.setStatus(r.getStatus()==null||r.getStatus().isBlank()?"PUBLISHED":r.getStatus());
    }
    private AssignmentVO toVO(Assignment a){
        AssignmentVO vo=AssignmentVO.from(a);
        Course c=courseMapper.selectById(a.getCourseId()); vo.setCourseName(c==null?null:c.getName());
        ClassInfo cl=classMapper.selectById(a.getClassId()); vo.setClassName(cl==null?null:cl.getName());
        vo.setSubmittedCount(submissionMapper.selectCount(new LambdaQueryWrapper<Submission>().eq(Submission::getAssignmentId,a.getId())));
        vo.setTotalStudents(userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getClassId,a.getClassId()).eq(SysUser::getRole,"STUDENT")));
        if("STUDENT".equals(UserContext.getRole())){
            Submission mine=submissionMapper.selectOne(new LambdaQueryWrapper<Submission>().eq(Submission::getAssignmentId,a.getId()).eq(Submission::getStudentId,UserContext.getUserId()));
            vo.setMyStatus(mine==null?"NOT_SUBMITTED":mine.getStatus());
            vo.setMyScore(mine==null?null:mine.getScore());
        }
        if(a.getDeadline()!=null&&a.getDeadline().isBefore(LocalDateTime.now())&&"PUBLISHED".equals(vo.getStatus())) vo.setStatus("CLOSED");
        return vo;
    }
}
