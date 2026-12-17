package edu.jxust.assignment.service;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.jxust.assignment.common.BusinessException;
import edu.jxust.assignment.dto.MajorSaveRequest;
import edu.jxust.assignment.entity.ClassInfo;
import edu.jxust.assignment.entity.Major;
import edu.jxust.assignment.mapper.ClassInfoMapper;
import edu.jxust.assignment.mapper.MajorMapper;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class MajorService {
    private final MajorMapper majorMapper; private final ClassInfoMapper classInfoMapper;
    public MajorService(MajorMapper majorMapper, ClassInfoMapper classInfoMapper){this.majorMapper=majorMapper;this.classInfoMapper=classInfoMapper;}
    public Page<Major> page(long page,long size,String keyword){
        LambdaQueryWrapper<Major> w=new LambdaQueryWrapper<>();
        if(keyword!=null&&!keyword.isBlank()) w.like(Major::getName,keyword).or().like(Major::getCode,keyword);
        return majorMapper.selectPage(new Page<>(page,size),w.orderByAsc(Major::getId));
    }
    public List<Major> list(){return majorMapper.selectList(new LambdaQueryWrapper<Major>().orderByAsc(Major::getId));}
    public Major getById(Long id){Major m=majorMapper.selectById(id); if(m==null) throw new BusinessException("专业不存在"); return m;}
    public void create(MajorSaveRequest r){checkCode(r.getCode(),null); Major m=new Major(); m.setName(r.getName()); m.setCode(r.getCode()); majorMapper.insert(m);}
    public void update(Long id,MajorSaveRequest r){Major m=getById(id); checkCode(r.getCode(),id); m.setName(r.getName()); m.setCode(r.getCode()); majorMapper.updateById(m);}
    public void delete(Long id){getById(id); Long n=classInfoMapper.selectCount(new LambdaQueryWrapper<ClassInfo>().eq(ClassInfo::getMajorId,id)); if(n>0) throw new BusinessException("该专业下还有班级，不能删除"); majorMapper.deleteById(id);}
    private void checkCode(String code,Long excludeId){LambdaQueryWrapper<Major> w=new LambdaQueryWrapper<Major>().eq(Major::getCode,code); if(excludeId!=null) w.ne(Major::getId,excludeId); if(majorMapper.selectCount(w)>0) throw new BusinessException("专业代码已存在");}
}
