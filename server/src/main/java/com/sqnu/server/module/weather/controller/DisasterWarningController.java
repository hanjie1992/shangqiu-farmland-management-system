package com.sqnu.server.module.weather.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.weather.dto.DisasterWarningDTO;
import com.sqnu.server.module.weather.entity.DisasterWarning;
import com.sqnu.server.module.weather.service.DisasterWarningService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 灾害预警控制器
 */
@Tag(name = "灾害预警管理", description = "灾害预警信息的增删改查及活跃预警查询接口")
@RestController
@RequestMapping("/api/v1/weather/warning")
@RequiredArgsConstructor
public class DisasterWarningController {

    private final DisasterWarningService disasterWarningService;

    /**
     * 分页查询灾害预警
     */
    @Operation(summary = "分页查询灾害预警")
    @GetMapping("/page")
    public Result<Page<DisasterWarning>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String warningType) {
        return Result.data(disasterWarningService.page(page, size, warningType));
    }

    /**
     * 获取当前活跃的预警信息
     */
    @Operation(summary = "获取当前活跃的预警信息")
    @GetMapping("/active")
    public Result<List<DisasterWarning>> getActiveWarnings() {
        return Result.data(disasterWarningService.getActiveWarnings());
    }

    /**
     * 根据ID查询灾害预警详情
     */
    @Operation(summary = "根据ID查询灾害预警详情")
    @GetMapping("/{id}")
    public Result<DisasterWarning> getById(@PathVariable Long id) {
        DisasterWarning warning = disasterWarningService.getById(id);
        if (warning == null) {
            return Result.error("灾害预警不存在");
        }
        return Result.data(warning);
    }

    /**
     * 新增灾害预警
     */
    @Operation(summary = "新增灾害预警")
    @PostMapping
    public Result<DisasterWarning> create(@Valid @RequestBody DisasterWarningDTO dto) {
        return Result.success("新增成功", disasterWarningService.create(dto));
    }

    /**
     * 更新灾害预警
     */
    @Operation(summary = "更新灾害预警")
    @PutMapping("/{id}")
    public Result<DisasterWarning> update(@PathVariable Long id, @Valid @RequestBody DisasterWarningDTO dto) {
        DisasterWarning warning = disasterWarningService.update(id, dto);
        if (warning == null) {
            return Result.error("灾害预警不存在");
        }
        return Result.success("更新成功", warning);
    }

    /**
     * 删除灾害预警
     */
    @Operation(summary = "删除灾害预警")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        disasterWarningService.delete(id);
        return Result.success("删除成功");
    }
}
