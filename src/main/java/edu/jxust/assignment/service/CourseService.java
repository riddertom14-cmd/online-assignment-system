package edu.jxust.assignment.service;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.jxust.assignment.common.BusinessException;
import edu.jxust.assignment.common.PageResult;
import edu.jxust.assignment.dto.CourseSaveRequest;
import edu.jxust.assignment.dto.CourseVO;
import edu.jxust.assignment.entity.*;
import edu.jxust.assignment.mapper.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*; import java.util.stream.Collectors;
@Service
public class CourseService {
    private final CourseMapper courseMapper; private final CourseClassMapper courseClassMapper;
    private final SysUserMapper userMapper; private final ClassInfoMapper classMapper; private final AssignmentMapper assignmentMapper;
    public CourseService(CourseMapper c,CourseClassMapper cc,SysUserMapper u,ClassInfoMapper cl,AssignmentMapper a){courseMapper=c;courseClassMapper=cc;userMapper=u;classMapper=cl;assignmentMapper=a;}
    public PageResult<CourseVO> page(long page,long size,String keyword){
        LambdaQueryWrapper<Course> w=new LambdaQueryWrapper<>();
        if(keyword!=null&&!keyword.isBlank()) w.like(Course::getName,keyword).or().like(Course::getCode,keyword);
        Page<Course> p=courseMapper.selectPage(new Page<>(page,size),w.orderByAsc(Course::getId));
        return new PageResult<>(p.getRecords().stream().map(this::toVO).toList(),p.getTotal(),p.getCurrent(),p.getSize());
    }
    public List<CourseVO> list(){return courseMapper.selectList(new LambdaQueryWrapper<Course>().orderByAsc(Course::getId)).stream().map(this::toVO).toList();}
    public Course getById(Long id){Course c=courseMapper.selectById(id); if(c==null) throw new BusinessException("课程不存在"); return c;}
    @Transactional
    public void create(CourseSaveRequest r){checkTeacher(r.getTeacherId()); checkCode(r.getCode(),null); Course c=new Course(); copy(r,c); courseMapper.insert(c); saveClasses(c.getId(),r.getClassIds());}
    @Transactional
    public void update(Long id,CourseSaveRequest r){Course c=getById(id); checkTeacher(r.getTeacherId()); checkCode(r.getCode(),id); copy(r,c); courseMapper.updateById(c); courseClassMapper.delete(new LambdaQueryWrapper<CourseClass>().eq(CourseClass::getCourseId,id)); saveClasses(id,r.getClassIds());}
    @Transactional
    public void delete(Long id){getById(id); Long n=assignmentMapper.selectCount(new LambdaQueryWrapper<Assignment>().eq(Assignment::getCourseId,id)); if(n>0) throw new BusinessException("该课程下还有作业，不能删除"); courseClassMapper.delete(new LambdaQueryWrapper<CourseClass>().eq(CourseClass::getCourseId,id)); courseMapper.deleteById(id);}
    private CourseVO toVO(Course c){
        CourseVO vo=CourseVO.from(c); SysUser t=userMapper.selectById(c.getTeacherId()); vo.setTeacherName(t==null?null:t.getRealName());
        List<CourseClass> links=courseClassMapper.selectList(new LambdaQueryWrapper<CourseClass>().eq(CourseClass::getCourseId,c.getId()));
        vo.setClassIds(links.stream().map(CourseClass::getClassId).toList());
        Map<Long,String> names=classMapper.selectList(null).stream().collect(Collectors.toMap(ClassInfo::getId,ClassInfo::getName));
        vo.setClassNames(vo.getClassIds().stream().map(names::get).toList()); return vo;
    }
    private void copy(CourseSaveRequest r,Course c){c.setName(r.getName());c.setCode(r.getCode());c.setTeacherId(r.getTeacherId());c.setCredit(r.getCredit());c.setSemester(r.getSemester());c.setDescription(r.getDescription());}
    private void saveClasses(Long courseId,List<Long> classIds){if(classIds==null) return; for(Long classId:new LinkedHashSet<>(classIds)){if(classMapper.selectById(classId)==null) throw new BusinessException("班级不存在："+classId); CourseClass cc=new CourseClass(); cc.setCourseId(courseId); cc.setClassId(classId); courseClassMapper.insert(cc);}}
    private void checkTeacher(Long id){SysUser u=userMapper.selectById(id); if(u==null||!"TEACHER".equals(u.getRole())) throw new BusinessException("授课教师不存在");}
    private void checkCode(String code,Long excludeId){LambdaQueryWrapper<Course> w=new LambdaQueryWrapper<Course>().eq(Course::getCode,code); if(excludeId!=null) w.ne(Course::getId,excludeId); if(courseMapper.selectCount(w)>0) throw new BusinessException("课程代码已存在");}
}
