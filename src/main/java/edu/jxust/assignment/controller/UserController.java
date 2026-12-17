package edu.jxust.assignment.controller;
import edu.jxust.assignment.common.*;
import edu.jxust.assignment.dto.UserSaveRequest;
import edu.jxust.assignment.dto.UserVO;
import edu.jxust.assignment.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService service;
    public UserController(UserService service){this.service=service;}
    @GetMapping public Result<PageResult<UserVO>> page(@RequestParam(defaultValue="1") long page,@RequestParam(defaultValue="10") long size,@RequestParam(required=false) String keyword,@RequestParam(required=false) String role){RoleChecker.requireAdmin(); return Result.success(service.page(page,size,keyword,role));}
    @GetMapping("/list") public Result<List<UserVO>> list(@RequestParam(required=false) String role){RoleChecker.requireTeacherOrAdmin(); return Result.success(service.listByRole(role));}
    @PostMapping public Result<Void> create(@Valid @RequestBody UserSaveRequest request){RoleChecker.requireAdmin(); service.create(request); return Result.success();}
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id,@Valid @RequestBody UserSaveRequest request){RoleChecker.requireAdmin(); service.update(id,request); return Result.success();}
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id){RoleChecker.requireAdmin(); service.delete(id); return Result.success();}
}
