package edu.jxust.assignment.controller;
import edu.jxust.assignment.common.*;
import edu.jxust.assignment.dto.*;
import edu.jxust.assignment.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/submissions")
public class SubmissionController {
    private final SubmissionService service;
    public SubmissionController(SubmissionService service){this.service=service;}
    @GetMapping public Result<PageResult<SubmissionVO>> page(@RequestParam(defaultValue="1") long page,@RequestParam(defaultValue="10") long size,@RequestParam(required=false) Long assignmentId,@RequestParam(required=false) String status){return Result.success(service.page(page,size,assignmentId,status));}
    @GetMapping("/unsubmitted") public Result<List<UserVO>> unsubmitted(@RequestParam Long assignmentId){RoleChecker.requireTeacherOrAdmin(); return Result.success(service.unsubmitted(assignmentId));}
    @LogOperation("提交作业") @PostMapping public Result<Void> submit(@Valid @RequestBody SubmissionSubmitRequest r){service.submit(r); return Result.success();}
    @LogOperation("批改作业") @PutMapping("/{id}/grade") public Result<Void> grade(@PathVariable Long id,@RequestBody GradeRequest r){service.grade(id,r); return Result.success();}
}
