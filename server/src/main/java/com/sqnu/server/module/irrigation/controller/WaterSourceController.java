package com.sqnu.server.module.irrigation.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.irrigation.dto.WaterSourceDTO;
import com.sqnu.server.module.irrigation.entity.WaterSource;
import com.sqnu.server.module.irrigation.service.WaterSourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

/**
 * 水源控制器
 */
@Tag(name = "水源管理", description = "水源信息的增删改查接口")
@RestController
@RequestMapping("/api/v1/irrigation/source")
@RequiredArgsConstructor
public class WaterSourceController {

    private final WaterSourceService waterSourceService;

    /**
     * 分页查询水源
     */
    @Operation(summary = "分页查询水源")
    @GetMapping("/page")
    public Result<Page<WaterSource>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.data(waterSourceService.page(page, size));
    }

    /**
     * 根据ID查询水源详情
     */
    @Operation(summary = "根据ID查询水源详情")
    @GetMapping("/{id}")
    public Result<WaterSource> getById(@PathVariable Long id) {
        WaterSource source = waterSourceService.getById(id);
        if (source == null) {
            return Result.error("水源不存在");
        }
        return Result.data(source);
    }

    /**
     * 新增水源
     */
    @Operation(summary = "新增水源")
    @PostMapping
    public Result<WaterSource> create(@Valid @RequestBody WaterSourceDTO dto) {
        return Result.success("新增成功", waterSourceService.create(dto));
    }

    /**
     * 更新水源
     */
    @Operation(summary = "更新水源")
    @PutMapping("/{id}")
    public Result<WaterSource> update(@PathVariable Long id, @Valid @RequestBody WaterSourceDTO dto) {
        WaterSource source = waterSourceService.update(id, dto);
        if (source == null) {
            return Result.error("水源不存在");
        }
        return Result.success("更新成功", source);
    }

    /**
     * 删除水源
     */
    @Operation(summary = "删除水源")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        waterSourceService.delete(id);
        return Result.success("删除成功");
    }
}
