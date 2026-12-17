package edu.jxust.assignment.controller;
import edu.jxust.assignment.common.PageResult;
import edu.jxust.assignment.common.Result;
import edu.jxust.assignment.common.RoleChecker;
import edu.jxust.assignment.dto.ClassSaveRequest;
import edu.jxust.assignment.service.ClassInfoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/classes")
public class ClassController {
    private final ClassInfoService service;
    public ClassController(ClassInfoService service){this.service=service;}

    @GetMapping public Result<PageResult<edu.jxust.assignment.dto.ClassVO>> page(@RequestParam(defaultValue="1") long page,@RequestParam(defaultValue="10") long size,@RequestParam(required=false) String keyword,@RequestParam(required=false) Long majorId){return Result.success(service.page(page,size,keyword,majorId));}
    @GetMapping("/list") public Result<List<edu.jxust.assignment.dto.ClassVO>> list(){return Result.success(service.list());}

    @PostMapping public Result<Void> create(@Valid @RequestBody ClassSaveRequest request){RoleChecker.requireAdmin(); service.create(request); return Result.success();}
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id,@Valid @RequestBody ClassSaveRequest request){RoleChecker.requireAdmin(); service.update(id,request); return Result.success();}
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id){RoleChecker.requireAdmin(); service.delete(id); return Result.success();}
}
