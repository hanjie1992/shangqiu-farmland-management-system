package com.sqnu.server.module.farmland.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.farmland.dto.SoilSampleDTO;
import com.sqnu.server.module.farmland.entity.SoilSample;
import com.sqnu.server.module.farmland.service.SoilSampleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 土壤采样记录控制器
 */
@Tag(name = "土壤采样管理", description = "土壤采样记录的增删改查及趋势分析接口")
@RestController
@RequestMapping("/api/v1/farmland/soil")
@RequiredArgsConstructor
public class SoilSampleController {

    private final SoilSampleService soilSampleService;

    /**
     * 分页查询土壤采样记录
     *
     * @param page   页码，默认1
     * @param size   每页条数，默认10
     * @param plotId 地块ID（可选）
     */
    @Operation(summary = "分页查询土壤采样记录")
    @GetMapping("/page")
    public Result<Page<SoilSample>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long plotId) {
        return Result.data(soilSampleService.page(page, size, plotId));
    }

    /**
     * 获取土壤指标趋势数据
     *
     * @param plotId    地块ID
     * @param indicator 指标名称（organicMatter/totalN/availableP/availableK/ph/saltContent）
     */
    @Operation(summary = "获取土壤指标趋势数据")
    @GetMapping("/trend/{plotId}")
    public Result<List<Map<String, Object>>> getTrendData(
            @PathVariable Long plotId,
            @RequestParam(defaultValue = "organicMatter") String indicator) {
        return Result.data(soilSampleService.getTrendData(plotId, indicator));
    }

    /**
     * 根据ID查询采样记录详情
     */
    @Operation(summary = "根据ID查询采样记录详情")
    @GetMapping("/{id}")
    public Result<SoilSample> getById(@PathVariable Long id) {
        SoilSample sample = soilSampleService.getById(id);
        if (sample == null) {
            return Result.error("采样记录不存在");
        }
        return Result.data(sample);
    }

    /**
     * 新增土壤采样记录
     */
    @Operation(summary = "新增土壤采样记录")
    @PostMapping
    public Result<SoilSample> create(@Valid @RequestBody SoilSampleDTO dto) {
        return Result.success("新增成功", soilSampleService.create(dto));
    }

    /**
     * 更新土壤采样记录
     */
    @Operation(summary = "更新土壤采样记录")
    @PutMapping("/{id}")
    public Result<SoilSample> update(@PathVariable Long id, @Valid @RequestBody SoilSampleDTO dto) {
        SoilSample sample = soilSampleService.update(id, dto);
        if (sample == null) {
            return Result.error("采样记录不存在");
        }
        return Result.success("更新成功", sample);
    }

    /**
     * 删除土壤采样记录
     */
    @Operation(summary = "删除土壤采样记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        soilSampleService.delete(id);
        return Result.success("删除成功");
    }
}
