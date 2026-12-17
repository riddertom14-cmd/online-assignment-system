package edu.jxust.assignment.service;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.jxust.assignment.common.BusinessException;
import edu.jxust.assignment.common.PageResult;
import edu.jxust.assignment.common.UserContext;
import edu.jxust.assignment.dto.UserSaveRequest;
import edu.jxust.assignment.dto.UserVO;
import edu.jxust.assignment.entity.ClassInfo;
import edu.jxust.assignment.entity.SysUser;
import edu.jxust.assignment.mapper.ClassInfoMapper;
import edu.jxust.assignment.mapper.SysUserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.*; import java.util.stream.Collectors;
@Service
public class UserService {
    private final SysUserMapper userMapper; private final ClassInfoMapper classMapper;
    private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
    public UserService(SysUserMapper u,ClassInfoMapper c){userMapper=u;classMapper=c;}
    public PageResult<UserVO> page(long page,long size,String keyword,String role){
        LambdaQueryWrapper<SysUser> w=new LambdaQueryWrapper<>();
        if(keyword!=null&&!keyword.isBlank()) w.and(x->x.like(SysUser::getUsername,keyword).or().like(SysUser::getRealName,keyword));
        if(role!=null&&!role.isBlank()) w.eq(SysUser::getRole,role);
        Page<SysUser> p=userMapper.selectPage(new Page<>(page,size),w.orderByAsc(SysUser::getId));
        Map<Long,String> names=classMapper.selectList(null).stream().collect(Collectors.toMap(ClassInfo::getId,ClassInfo::getName));
        List<UserVO> records=p.getRecords().stream().map(u->{UserVO vo=UserVO.from(u); vo.setClassName(names.get(u.getClassId())); return vo;}).toList();
        return new PageResult<>(records,p.getTotal(),p.getCurrent(),p.getSize());
    }
    public List<UserVO> listByRole(String role){return page(1,1000,null,role).getRecords();}
    public SysUser getById(Long id){SysUser u=userMapper.selectById(id); if(u==null) throw new BusinessException("用户不存在"); return u;}
    public void create(UserSaveRequest r){
        checkUsername(r.getUsername(),null); checkRoleClass(r);
        SysUser u=new SysUser(); copy(r,u);
        String pwd=(r.getPassword()==null||r.getPassword().isBlank())?"123456":r.getPassword();
        u.setPasswordHash(encoder.encode(pwd)); u.setStatus(r.getStatus()==null?1:r.getStatus()); userMapper.insert(u);
    }
    public void update(Long id,UserSaveRequest r){
        SysUser u=getById(id); checkUsername(r.getUsername(),id); checkRoleClass(r); copy(r,u);
        if(r.getPassword()!=null&&!r.getPassword().isBlank()) u.setPasswordHash(encoder.encode(r.getPassword()));
        if(r.getStatus()!=null) u.setStatus(r.getStatus()); userMapper.updateById(u);
    }
    public void delete(Long id){
        if(id.equals(UserContext.getUserId())) throw new BusinessException("不能删除当前登录账号");
        getById(id); userMapper.deleteById(id);
    }
    private void copy(UserSaveRequest r,SysUser u){u.setUsername(r.getUsername());u.setRealName(r.getRealName());u.setRole(r.getRole());u.setClassId("STUDENT".equals(r.getRole())?r.getClassId():null);u.setPhone(r.getPhone());u.setEmail(r.getEmail());}
    private void checkRoleClass(UserSaveRequest r){
        if(!List.of("ADMIN","TEACHER","STUDENT").contains(r.getRole())) throw new BusinessException("角色不合法");
        if("STUDENT".equals(r.getRole())&&(r.getClassId()==null||classMapper.selectById(r.getClassId())==null)) throw new BusinessException("学生必须选择存在的班级");
    }
    private void checkUsername(String username,Long excludeId){LambdaQueryWrapper<SysUser> w=new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername,username); if(excludeId!=null) w.ne(SysUser::getId,excludeId); if(userMapper.selectCount(w)>0) throw new BusinessException("用户名已存在");}
}
