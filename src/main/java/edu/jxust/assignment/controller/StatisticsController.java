package edu.jxust.assignment.controller;
import edu.jxust.assignment.common.Result;
import edu.jxust.assignment.dto.StatisticsVO;
import edu.jxust.assignment.service.StatisticsService;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/statistics")
public class StatisticsController {
    private final StatisticsService service;
    public StatisticsController(StatisticsService service){this.service=service;}
    @GetMapping("/overview") public Result<StatisticsVO> overview(){return Result.success(service.overview());}
}
