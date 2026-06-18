package com.sqnu.server.module.irrigation.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.irrigation.dto.IrrigationRecordDTO;
import com.sqnu.server.module.irrigation.entity.IrrigationRecord;
import com.sqnu.server.module.irrigation.service.IrrigationRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 灌溉记录控制器
 */
@Tag(name = "灌溉记录管理", description = "灌溉记录的增删改查及用水统计接口")
@RestController
@RequestMapping("/api/v1/irrigation/record")
@RequiredArgsConstructor
public class IrrigationRecordController {

    private final IrrigationRecordService irrigationRecordService;

    /**
     * 分页查询灌溉记录
     */
    @Operation(summary = "分页查询灌溉记录")
    @GetMapping("/page")
    public Result<Page<IrrigationRecord>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long plotId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return Result.data(irrigationRecordService.page(page, size, plotId, startDate, endDate));
    }

    /**
     * 获取用水量统计
     */
    @Operation(summary = "获取用水量统计")
    @GetMapping("/stats")
    public Result<List<Map<String, Object>>> getWaterUsageStats(@RequestParam Integer year) {
        return Result.data(irrigationRecordService.getWaterUsageStats(year));
    }

    /**
     * 根据ID查询灌溉记录详情
     */
    @Operation(summary = "根据ID查询灌溉记录详情")
    @GetMapping("/{id}")
    public Result<IrrigationRecord> getById(@PathVariable Long id) {
        IrrigationRecord record = irrigationRecordService.getById(id);
        if (record == null) {
            return Result.error("灌溉记录不存在");
        }
        return Result.data(record);
    }

    /**
     * 新增灌溉记录
     */
    @Operation(summary = "新增灌溉记录")
    @PostMapping
    public Result<IrrigationRecord> create(@Valid @RequestBody IrrigationRecordDTO dto) {
        return Result.success("新增成功", irrigationRecordService.create(dto));
    }

    /**
     * 更新灌溉记录
     */
    @Operation(summary = "更新灌溉记录")
    @PutMapping("/{id}")
    public Result<IrrigationRecord> update(@PathVariable Long id, @Valid @RequestBody IrrigationRecordDTO dto) {
        IrrigationRecord record = irrigationRecordService.update(id, dto);
        if (record == null) {
            return Result.error("灌溉记录不存在");
        }
        return Result.success("更新成功", record);
    }

    /**
     * 删除灌溉记录
     */
    @Operation(summary = "删除灌溉记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        irrigationRecordService.delete(id);
        return Result.success("删除成功");
    }
}
