package com.sqnu.server.module.crop.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.crop.dto.CropGrowthRecordDTO;
import com.sqnu.server.module.crop.entity.CropGrowthRecord;
import com.sqnu.server.module.crop.service.CropGrowthRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 作物生长记录控制器
 */
@Tag(name = "作物生长记录", description = "作物生长记录的增删改查及生长曲线接口")
@RestController
@RequestMapping("/api/v1/crop/growth")
@RequiredArgsConstructor
public class CropGrowthRecordController {

    private final CropGrowthRecordService cropGrowthRecordService;

    /**
     * 分页查询作物生长记录
     */
    @Operation(summary = "分页查询作物生长记录")
    @GetMapping("/page")
    public Result<Page<CropGrowthRecord>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long planId) {
        return Result.data(cropGrowthRecordService.page(page, size, planId));
    }

    /**
     * 获取作物生长曲线数据
     */
    @Operation(summary = "获取作物生长曲线数据")
    @GetMapping("/chart/{planId}")
    public Result<List<Map<String, Object>>> getGrowthChart(@PathVariable Long planId) {
        return Result.data(cropGrowthRecordService.getGrowthChart(planId));
    }

    /**
     * 根据ID查询生长记录详情
     */
    @Operation(summary = "根据ID查询生长记录详情")
    @GetMapping("/{id}")
    public Result<CropGrowthRecord> getById(@PathVariable Long id) {
        CropGrowthRecord record = cropGrowthRecordService.getById(id);
        if (record == null) {
            return Result.error("生长记录不存在");
        }
        return Result.data(record);
    }

    /**
     * 新增作物生长记录
     */
    @Operation(summary = "新增作物生长记录")
    @PostMapping
    public Result<CropGrowthRecord> create(@Valid @RequestBody CropGrowthRecordDTO dto) {
        return Result.success("新增成功", cropGrowthRecordService.create(dto));
    }

    /**
     * 更新作物生长记录
     */
    @Operation(summary = "更新作物生长记录")
    @PutMapping("/{id}")
    public Result<CropGrowthRecord> update(@PathVariable Long id, @Valid @RequestBody CropGrowthRecordDTO dto) {
        CropGrowthRecord record = cropGrowthRecordService.update(id, dto);
        if (record == null) {
            return Result.error("生长记录不存在");
        }
        return Result.success("更新成功", record);
    }

    /**
     * 删除作物生长记录
     */
    @Operation(summary = "删除作物生长记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        cropGrowthRecordService.delete(id);
        return Result.success("删除成功");
    }
}
