package com.sqnu.server.module.pest.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.pest.dto.PesticideUsageDTO;
import com.sqnu.server.module.pest.entity.PesticideUsage;
import com.sqnu.server.module.pest.service.PesticideUsageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * 农药使用记录控制器
 */
@Tag(name = "农药使用管理", description = "农药使用记录的增删改查接口")
@RestController
@RequestMapping("/api/v1/pest/pesticide")
@RequiredArgsConstructor
public class PesticideUsageController {

    private final PesticideUsageService pesticideUsageService;

    /**
     * 分页查询农药使用记录
     */
    @Operation(summary = "分页查询农药使用记录")
    @GetMapping("/page")
    public Result<Page<PesticideUsage>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long plotId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return Result.data(pesticideUsageService.page(page, size, plotId, startDate, endDate));
    }

    /**
     * 根据ID查询农药使用记录详情
     */
    @Operation(summary = "根据ID查询农药使用记录详情")
    @GetMapping("/{id}")
    public Result<PesticideUsage> getById(@PathVariable Long id) {
        PesticideUsage usage = pesticideUsageService.getById(id);
        if (usage == null) {
            return Result.error("农药使用记录不存在");
        }
        return Result.data(usage);
    }

    /**
     * 新增农药使用记录
     */
    @Operation(summary = "新增农药使用记录")
    @PostMapping
    public Result<PesticideUsage> create(@Valid @RequestBody PesticideUsageDTO dto) {
        return Result.success("新增成功", pesticideUsageService.create(dto));
    }

    /**
     * 更新农药使用记录
     */
    @Operation(summary = "更新农药使用记录")
    @PutMapping("/{id}")
    public Result<PesticideUsage> update(@PathVariable Long id, @Valid @RequestBody PesticideUsageDTO dto) {
        PesticideUsage usage = pesticideUsageService.update(id, dto);
        if (usage == null) {
            return Result.error("农药使用记录不存在");
        }
        return Result.success("更新成功", usage);
    }

    /**
     * 删除农药使用记录
     */
    @Operation(summary = "删除农药使用记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        pesticideUsageService.delete(id);
        return Result.success("删除成功");
    }
}
