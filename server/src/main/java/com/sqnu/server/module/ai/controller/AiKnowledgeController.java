package com.sqnu.server.module.ai.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.ai.dto.AiKnowledgeBaseDTO;
import com.sqnu.server.module.ai.entity.AiKnowledgeBase;
import com.sqnu.server.module.ai.service.AiKnowledgeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

/**
 * AI知识库控制器
 */
@Tag(name = "AI知识库", description = "AI知识库的增删改查接口")
@RestController
@RequestMapping("/api/v1/ai/knowledge")
@RequiredArgsConstructor
public class AiKnowledgeController {

    private final AiKnowledgeService aiKnowledgeService;

    /**
     * 分页查询AI知识库
     */
    @Operation(summary = "分页查询AI知识库")
    @GetMapping("/page")
    public Result<Page<AiKnowledgeBase>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        return Result.data(aiKnowledgeService.page(page, size, keyword, category));
    }

    /**
     * 根据ID查询知识详情（同时增加浏览次数）
     */
    @Operation(summary = "根据ID查询知识详情")
    @GetMapping("/{id}")
    public Result<AiKnowledgeBase> getById(@PathVariable Long id) {
        AiKnowledgeBase knowledge = aiKnowledgeService.getById(id);
        if (knowledge == null) {
            return Result.error("知识不存在");
        }
        // 增加浏览次数
        aiKnowledgeService.incrementViewCount(id);
        return Result.data(knowledge);
    }

    /**
     * 新增AI知识
     */
    @Operation(summary = "新增AI知识")
    @PostMapping
    public Result<AiKnowledgeBase> create(@Valid @RequestBody AiKnowledgeBaseDTO dto) {
        return Result.success("新增成功", aiKnowledgeService.create(dto));
    }

    /**
     * 更新AI知识
     */
    @Operation(summary = "更新AI知识")
    @PutMapping("/{id}")
    public Result<AiKnowledgeBase> update(@PathVariable Long id, @Valid @RequestBody AiKnowledgeBaseDTO dto) {
        AiKnowledgeBase knowledge = aiKnowledgeService.update(id, dto);
        if (knowledge == null) {
            return Result.error("知识不存在");
        }
        return Result.success("更新成功", knowledge);
    }

    /**
     * 删除AI知识
     */
    @Operation(summary = "删除AI知识")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        aiKnowledgeService.delete(id);
        return Result.success("删除成功");
    }
}
