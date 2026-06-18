package com.sqnu.server.module.farmland.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.farmland.dto.SoilMoistureDTO;
import com.sqnu.server.module.farmland.entity.SoilMoisture;
import com.sqnu.server.module.farmland.service.SoilMoistureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

/**
 * 土壤墒情记录控制器
 */
@Tag(name = "土壤墒情监测", description = "土壤水分及地温监测数据的记录与查询接口")
@RestController
@RequestMapping("/api/v1/farmland/moisture")
@RequiredArgsConstructor
public class SoilMoistureController {

    private final SoilMoistureService soilMoistureService;

    /**
     * 分页查询土壤墒情记录
     *
     * @param page   页码，默认1
     * @param size   每页条数，默认10
     * @param plotId 地块ID（可选）
     */
    @Operation(summary = "分页查询土壤墒情记录")
    @GetMapping("/page")
    public Result<Page<SoilMoisture>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long plotId) {
        return Result.data(soilMoistureService.page(page, size, plotId));
    }

    /**
     * 获取指定地块的最新墒情数据
     */
    @Operation(summary = "获取最新墒情数据")
    @GetMapping("/latest/{plotId}")
    public Result<SoilMoisture> getLatest(@PathVariable Long plotId) {
        SoilMoisture moisture = soilMoistureService.getLatest(plotId);
        if (moisture == null) {
            return Result.error("未找到该地块的墒情数据");
        }
        return Result.data(moisture);
    }

    /**
     * 新增土壤墒情记录
     */
    @Operation(summary = "新增土壤墒情记录")
    @PostMapping
    public Result<SoilMoisture> create(@Valid @RequestBody SoilMoistureDTO dto) {
        return Result.success("新增成功", soilMoistureService.create(dto));
    }
}
