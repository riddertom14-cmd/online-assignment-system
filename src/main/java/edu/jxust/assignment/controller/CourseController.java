package edu.jxust.assignment.controller;
import edu.jxust.assignment.common.PageResult;
import edu.jxust.assignment.common.Result;
import edu.jxust.assignment.common.RoleChecker;
import edu.jxust.assignment.dto.CourseSaveRequest;
import edu.jxust.assignment.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseService service;
    public CourseController(CourseService service){this.service=service;}

    @GetMapping public Result<PageResult<edu.jxust.assignment.dto.CourseVO>> page(@RequestParam(defaultValue="1") long page,@RequestParam(defaultValue="10") long size,@RequestParam(required=false) String keyword){return Result.success(service.page(page,size,keyword));}
    @GetMapping("/list") public Result<List<edu.jxust.assignment.dto.CourseVO>> list(){return Result.success(service.list());}

    @PostMapping public Result<Void> create(@Valid @RequestBody CourseSaveRequest request){RoleChecker.requireAdmin(); service.create(request); return Result.success();}
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id,@Valid @RequestBody CourseSaveRequest request){RoleChecker.requireAdmin(); service.update(id,request); return Result.success();}
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id){RoleChecker.requireAdmin(); service.delete(id); return Result.success();}
}
