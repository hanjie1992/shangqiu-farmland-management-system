package com.sqnu.server.module.crop.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.crop.dto.CropVarietyDTO;
import com.sqnu.server.module.crop.entity.CropVariety;
import com.sqnu.server.module.crop.service.CropVarietyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 作物品种控制器
 */
@Tag(name = "作物品种管理", description = "作物品种的增删改查及分类统计接口")
@RestController
@RequestMapping("/api/v1/crop/variety")
@RequiredArgsConstructor
public class CropVarietyController {

    private final CropVarietyService cropVarietyService;

    /**
     * 分页查询作物品种
     */
    @Operation(summary = "分页查询作物品种")
    @GetMapping("/page")
    public Result<Page<CropVariety>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        return Result.data(cropVarietyService.page(page, size, keyword, category));
    }

    /**
     * 获取品种分类统计
     */
    @Operation(summary = "获取品种分类统计")
    @GetMapping("/stats")
    public Result<List<Map<String, Object>>> getCategoryStats() {
        return Result.data(cropVarietyService.getCategoryStats());
    }

    /**
     * 根据ID查询品种详情
     */
    @Operation(summary = "根据ID查询品种详情")
    @GetMapping("/{id}")
    public Result<CropVariety> getById(@PathVariable Long id) {
        CropVariety variety = cropVarietyService.getById(id);
        if (variety == null) {
            return Result.error("品种不存在");
        }
        return Result.data(variety);
    }

    /**
     * 新增作物品种
     */
    @Operation(summary = "新增作物品种")
    @PostMapping
    public Result<CropVariety> create(@Valid @RequestBody CropVarietyDTO dto) {
        return Result.success("新增成功", cropVarietyService.create(dto));
    }

    /**
     * 更新作物品种
     */
    @Operation(summary = "更新作物品种")
    @PutMapping("/{id}")
    public Result<CropVariety> update(@PathVariable Long id, @Valid @RequestBody CropVarietyDTO dto) {
        CropVariety variety = cropVarietyService.update(id, dto);
        if (variety == null) {
            return Result.error("品种不存在");
        }
        return Result.success("更新成功", variety);
    }

    /**
     * 删除作物品种
     */
    @Operation(summary = "删除作物品种")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        cropVarietyService.delete(id);
        return Result.success("删除成功");
    }
}
