package edu.jxust.assignment.controller;
import edu.jxust.assignment.common.PageResult;
import edu.jxust.assignment.common.Result;
import edu.jxust.assignment.common.RoleChecker;
import edu.jxust.assignment.dto.MajorSaveRequest;
import edu.jxust.assignment.service.MajorService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/majors")
public class MajorController {
    private final MajorService service;
    public MajorController(MajorService service){this.service=service;}

    @GetMapping public Result<PageResult<edu.jxust.assignment.entity.Major>> page(@RequestParam(defaultValue="1") long page,@RequestParam(defaultValue="10") long size,@RequestParam(required=false) String keyword){return Result.success(PageResult.of(service.page(page,size,keyword)));}
    @GetMapping("/list") public Result<List<edu.jxust.assignment.entity.Major>> list(){return Result.success(service.list());}

    @PostMapping public Result<Void> create(@Valid @RequestBody MajorSaveRequest request){RoleChecker.requireAdmin(); service.create(request); return Result.success();}
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id,@Valid @RequestBody MajorSaveRequest request){RoleChecker.requireAdmin(); service.update(id,request); return Result.success();}
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id){RoleChecker.requireAdmin(); service.delete(id); return Result.success();}
}
