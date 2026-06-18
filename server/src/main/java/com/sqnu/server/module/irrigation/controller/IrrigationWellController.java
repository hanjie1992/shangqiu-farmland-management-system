package com.sqnu.server.module.irrigation.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.irrigation.dto.IrrigationWellDTO;
import com.sqnu.server.module.irrigation.entity.IrrigationWell;
import com.sqnu.server.module.irrigation.service.IrrigationWellService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

/**
 * 灌溉机井控制器
 */
@Tag(name = "灌溉机井管理", description = "灌溉机井的增删改查接口")
@RestController
@RequestMapping("/api/v1/irrigation/well")
@RequiredArgsConstructor
public class IrrigationWellController {

    private final IrrigationWellService irrigationWellService;

    /**
     * 分页查询灌溉机井
     */
    @Operation(summary = "分页查询灌溉机井")
    @GetMapping("/page")
    public Result<Page<IrrigationWell>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long waterSourceId) {
        return Result.data(irrigationWellService.page(page, size, waterSourceId));
    }

    /**
     * 根据ID查询机井详情
     */
    @Operation(summary = "根据ID查询机井详情")
    @GetMapping("/{id}")
    public Result<IrrigationWell> getById(@PathVariable Long id) {
        IrrigationWell well = irrigationWellService.getById(id);
        if (well == null) {
            return Result.error("机井不存在");
        }
        return Result.data(well);
    }

    /**
     * 新增灌溉机井
     */
    @Operation(summary = "新增灌溉机井")
    @PostMapping
    public Result<IrrigationWell> create(@Valid @RequestBody IrrigationWellDTO dto) {
        return Result.success("新增成功", irrigationWellService.create(dto));
    }

    /**
     * 更新灌溉机井
     */
    @Operation(summary = "更新灌溉机井")
    @PutMapping("/{id}")
    public Result<IrrigationWell> update(@PathVariable Long id, @Valid @RequestBody IrrigationWellDTO dto) {
        IrrigationWell well = irrigationWellService.update(id, dto);
        if (well == null) {
            return Result.error("机井不存在");
        }
        return Result.success("更新成功", well);
    }

    /**
     * 删除灌溉机井
     */
    @Operation(summary = "删除灌溉机井")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        irrigationWellService.delete(id);
        return Result.success("删除成功");
    }
}
