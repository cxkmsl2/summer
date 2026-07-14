package com.factory.controller;

import com.factory.common.Result;
import com.factory.dto.*;
import com.factory.service.IWorkReportService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/operator")
public class WorkReportController {

    @Autowired
    private IWorkReportService workReportService;

    @PostMapping("/start")
    public Result<?> startWork(@Valid @RequestBody WorkReportRequest request, Authentication auth) {
        Long userId = Long.valueOf(auth.getPrincipal().toString());
        workReportService.startWork(request, userId);
        return Result.ok();
    }

    @PostMapping("/report")
    public Result<?> reportWork(@Valid @RequestBody WorkReportRequest request, Authentication auth) {
        Long userId = Long.valueOf(auth.getPrincipal().toString());
        workReportService.reportWork(request, userId);
        return Result.ok();
    }

    @GetMapping("/tasks")
    public Result<List<WorkOrderStepVO>> getTasks(Authentication auth) {
        Long userId = Long.valueOf(auth.getPrincipal().toString());
        return Result.ok(workReportService.getOperatorTasks(userId));
    }
}
