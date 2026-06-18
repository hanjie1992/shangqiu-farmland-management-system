package com.sqnu.server.module.pest.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.pest.dto.PestMonitorRecordDTO;
import com.sqnu.server.module.pest.entity.PestMonitorRecord;
import com.sqnu.server.module.pest.service.PestMonitorService;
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
 * 病虫害监测记录控制器
 */
@Tag(name = "病虫害监测", description = "病虫害监测记录的增删改查及地图展示接口")
@RestController
@RequestMapping("/api/v1/pest/monitor")
@RequiredArgsConstructor
public class PestMonitorController {

    private final PestMonitorService pestMonitorService;

    /**
     * 分页查询病虫害监测记录
     */
    @Operation(summary = "分页查询病虫害监测记录")
    @GetMapping("/page")
    public Result<Page<PestMonitorRecord>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long plotId,
            @RequestParam(required = false) Long pestId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return Result.data(pestMonitorService.page(page, size, plotId, pestId, startDate, endDate));
    }

    /**
     * 获取地图展示数据
     */
    @Operation(summary = "获取地图展示数据")
    @GetMapping("/map-data")
    public Result<List<Map<String, Object>>> getMapData() {
        return Result.data(pestMonitorService.getMapData());
    }

    /**
     * 根据ID查询监测记录详情
     */
    @Operation(summary = "根据ID查询监测记录详情")
    @GetMapping("/{id}")
    public Result<PestMonitorRecord> getById(@PathVariable Long id) {
        PestMonitorRecord record = pestMonitorService.getById(id);
        if (record == null) {
            return Result.error("监测记录不存在");
        }
        return Result.data(record);
    }

    /**
     * 新增病虫害监测记录
     */
    @Operation(summary = "新增病虫害监测记录")
    @PostMapping
    public Result<PestMonitorRecord> create(@Valid @RequestBody PestMonitorRecordDTO dto) {
        return Result.success("新增成功", pestMonitorService.create(dto));
    }

    /**
     * 更新病虫害监测记录
     */
    @Operation(summary = "更新病虫害监测记录")
    @PutMapping("/{id}")
    public Result<PestMonitorRecord> update(@PathVariable Long id, @Valid @RequestBody PestMonitorRecordDTO dto) {
        PestMonitorRecord record = pestMonitorService.update(id, dto);
        if (record == null) {
            return Result.error("监测记录不存在");
        }
        return Result.success("更新成功", record);
    }

    /**
     * 删除病虫害监测记录
     */
    @Operation(summary = "删除病虫害监测记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        pestMonitorService.delete(id);
        return Result.success("删除成功");
    }
}
