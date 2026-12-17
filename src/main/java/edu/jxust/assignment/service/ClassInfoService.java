package edu.jxust.assignment.service;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.jxust.assignment.common.BusinessException;
import edu.jxust.assignment.common.PageResult;
import edu.jxust.assignment.dto.ClassSaveRequest;
import edu.jxust.assignment.dto.ClassVO;
import edu.jxust.assignment.entity.ClassInfo;
import edu.jxust.assignment.entity.Major;
import edu.jxust.assignment.entity.SysUser;
import edu.jxust.assignment.mapper.ClassInfoMapper;
import edu.jxust.assignment.mapper.MajorMapper;
import edu.jxust.assignment.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import java.util.List; import java.util.Map; import java.util.stream.Collectors;
@Service
public class ClassInfoService {
    private final ClassInfoMapper classMapper; private final MajorMapper majorMapper; private final SysUserMapper userMapper;
    public ClassInfoService(ClassInfoMapper c,MajorMapper m,SysUserMapper u){classMapper=c;majorMapper=m;userMapper=u;}
    public PageResult<ClassVO> page(long page,long size,String keyword,Long majorId){
        LambdaQueryWrapper<ClassInfo> w=new LambdaQueryWrapper<>();
        if(keyword!=null&&!keyword.isBlank()) w.like(ClassInfo::getName,keyword);
        if(majorId!=null) w.eq(ClassInfo::getMajorId,majorId);
        Page<ClassInfo> p=classMapper.selectPage(new Page<>(page,size),w.orderByAsc(ClassInfo::getId));
        Map<Long,String> names=majorMapper.selectList(null).stream().collect(Collectors.toMap(Major::getId,Major::getName));
        List<ClassVO> records=p.getRecords().stream().map(c->{ClassVO vo=ClassVO.from(c); vo.setMajorName(names.get(c.getMajorId())); return vo;}).toList();
        return new PageResult<>(records,p.getTotal(),p.getCurrent(),p.getSize());
    }
    public List<ClassVO> list(){return page(1,1000,null,null).getRecords();}
    public ClassInfo getById(Long id){ClassInfo c=classMapper.selectById(id); if(c==null) throw new BusinessException("班级不存在"); return c;}
    public void create(ClassSaveRequest r){checkMajor(r.getMajorId()); ClassInfo c=new ClassInfo(); c.setName(r.getName()); c.setMajorId(r.getMajorId()); c.setGrade(r.getGrade()); classMapper.insert(c);}
    public void update(Long id,ClassSaveRequest r){ClassInfo c=getById(id); checkMajor(r.getMajorId()); c.setName(r.getName()); c.setMajorId(r.getMajorId()); c.setGrade(r.getGrade()); classMapper.updateById(c);}
    public void delete(Long id){getById(id); Long n=userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getClassId,id)); if(n>0) throw new BusinessException("该班级下还有学生，不能删除"); classMapper.deleteById(id);}
    private void checkMajor(Long id){if(majorMapper.selectById(id)==null) throw new BusinessException("所属专业不存在");}
}
