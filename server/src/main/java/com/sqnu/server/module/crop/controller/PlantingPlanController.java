package com.sqnu.server.module.crop.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.crop.dto.PlantingPlanDTO;
import com.sqnu.server.module.crop.entity.PlantingPlan;
import com.sqnu.server.module.crop.service.PlantingPlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 种植计划控制器
 */
@Tag(name = "种植计划管理", description = "种植计划的增删改查及面积统计接口")
@RestController
@RequestMapping("/api/v1/crop/plan")
@RequiredArgsConstructor
public class PlantingPlanController {

    private final PlantingPlanService plantingPlanService;

    /**
     * 分页查询种植计划
     */
    @Operation(summary = "分页查询种植计划")
    @GetMapping("/page")
    public Result<Page<PlantingPlan>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long plotId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String status) {
        return Result.data(plantingPlanService.page(page, size, plotId, year, status));
    }

    /**
     * 获取种植面积统计
     */
    @Operation(summary = "获取种植面积统计")
    @GetMapping("/stats")
    public Result<List<Map<String, Object>>> getAreaStats(@RequestParam Integer year) {
        return Result.data(plantingPlanService.getAreaStats(year));
    }

    /**
     * 根据ID查询种植计划详情
     */
    @Operation(summary = "根据ID查询种植计划详情")
    @GetMapping("/{id}")
    public Result<PlantingPlan> getById(@PathVariable Long id) {
        PlantingPlan plan = plantingPlanService.getById(id);
        if (plan == null) {
            return Result.error("种植计划不存在");
        }
        return Result.data(plan);
    }

    /**
     * 新增种植计划
     */
    @Operation(summary = "新增种植计划")
    @PostMapping
    public Result<PlantingPlan> create(@Valid @RequestBody PlantingPlanDTO dto) {
        return Result.success("新增成功", plantingPlanService.create(dto));
    }

    /**
     * 更新种植计划
     */
    @Operation(summary = "更新种植计划")
    @PutMapping("/{id}")
    public Result<PlantingPlan> update(@PathVariable Long id, @Valid @RequestBody PlantingPlanDTO dto) {
        PlantingPlan plan = plantingPlanService.update(id, dto);
        if (plan == null) {
            return Result.error("种植计划不存在");
        }
        return Result.success("更新成功", plan);
    }

    /**
     * 删除种植计划
     */
    @Operation(summary = "删除种植计划")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        plantingPlanService.delete(id);
        return Result.success("删除成功");
    }
}
