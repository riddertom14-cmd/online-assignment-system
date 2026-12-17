package edu.jxust.assignment.controller;
import edu.jxust.assignment.common.*;
import edu.jxust.assignment.dto.*;
import edu.jxust.assignment.service.AssignmentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/assignments")
public class AssignmentController {
    private final AssignmentService service;
    public AssignmentController(AssignmentService service){this.service=service;}
    @GetMapping public Result<PageResult<AssignmentVO>> page(@RequestParam(defaultValue="1") long page,@RequestParam(defaultValue="10") long size,@RequestParam(required=false) String keyword,@RequestParam(required=false) Long courseId){return Result.success(service.page(page,size,keyword,courseId));}
    @GetMapping("/{id}") public Result<AssignmentVO> detail(@PathVariable Long id){return Result.success(service.detail(id));}
    @LogOperation("发布作业") @PostMapping public Result<Void> create(@Valid @RequestBody AssignmentSaveRequest r){service.create(r); return Result.success();}
    @LogOperation("修改作业") @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id,@Valid @RequestBody AssignmentSaveRequest r){service.update(id,r); return Result.success();}
    @LogOperation("删除作业") @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id){service.delete(id); return Result.success();}
}
