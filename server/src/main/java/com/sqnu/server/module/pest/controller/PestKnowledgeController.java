package com.sqnu.server.module.pest.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.pest.dto.PestDiseaseDictDTO;
import com.sqnu.server.module.pest.entity.PestDiseaseDict;
import com.sqnu.server.module.pest.service.PestKnowledgeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

/**
 * 病虫害知识库控制器
 */
@Tag(name = "病虫害知识库", description = "病虫害知识的增删改查接口")
@RestController
@RequestMapping("/api/v1/pest/knowledge")
@RequiredArgsConstructor
public class PestKnowledgeController {

    private final PestKnowledgeService pestKnowledgeService;

    /**
     * 分页查询病虫害知识
     */
    @Operation(summary = "分页查询病虫害知识")
    @GetMapping("/page")
    public Result<Page<PestDiseaseDict>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        return Result.data(pestKnowledgeService.page(page, size, keyword, category));
    }

    /**
     * 根据ID查询病虫害知识详情
     */
    @Operation(summary = "根据ID查询病虫害知识详情")
    @GetMapping("/{id}")
    public Result<PestDiseaseDict> getById(@PathVariable Long id) {
        PestDiseaseDict dict = pestKnowledgeService.getById(id);
        if (dict == null) {
            return Result.error("病虫害知识不存在");
        }
        return Result.data(dict);
    }

    /**
     * 新增病虫害知识
     */
    @Operation(summary = "新增病虫害知识")
    @PostMapping
    public Result<PestDiseaseDict> create(@Valid @RequestBody PestDiseaseDictDTO dto) {
        return Result.success("新增成功", pestKnowledgeService.create(dto));
    }

    /**
     * 更新病虫害知识
     */
    @Operation(summary = "更新病虫害知识")
    @PutMapping("/{id}")
    public Result<PestDiseaseDict> update(@PathVariable Long id, @Valid @RequestBody PestDiseaseDictDTO dto) {
        PestDiseaseDict dict = pestKnowledgeService.update(id, dto);
        if (dict == null) {
            return Result.error("病虫害知识不存在");
        }
        return Result.success("更新成功", dict);
    }

    /**
     * 删除病虫害知识
     */
    @Operation(summary = "删除病虫害知识")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        pestKnowledgeService.delete(id);
        return Result.success("删除成功");
    }
}
