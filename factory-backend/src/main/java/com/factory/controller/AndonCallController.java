package com.factory.controller;

import com.factory.common.Result;
import com.factory.dto.*;
import com.factory.service.IAndonCallService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/andon")
public class AndonCallController {

    @Autowired
    private IAndonCallService andonService;

    @GetMapping("/active")
    public Result<List<AndonCallVO>> activeList() {
        return Result.ok(andonService.listActive());
    }

    @PostMapping
    public Result<?> trigger(@Valid @RequestBody AndonCallForm form, Authentication auth) {
        Long callerId = Long.valueOf(auth.getPrincipal().toString());
        andonService.triggerAndon(form, callerId);
        return Result.ok();
    }

    @PutMapping("/{id}/handle")
    public Result<?> handle(@PathVariable Long id, Authentication auth) {
        Long handlerId = Long.valueOf(auth.getPrincipal().toString());
        andonService.handleAndon(id, handlerId);
        return Result.ok();
    }

    @PutMapping("/{id}/resolve")
    public Result<?> resolve(@PathVariable Long id, @RequestBody AndonResolveDTO dto) {
        andonService.resolveAndon(id, dto);
        return Result.ok();
    }
}
