package com.sqnu.server.module.ai.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.ai.entity.AiDiagnosisRecord;
import com.sqnu.server.module.ai.service.AiDiagnosisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * AI诊断控制器
 */
@Tag(name = "AI病虫害诊断", description = "AI图像识别病虫害诊断接口（模拟模式）")
@RestController
@RequestMapping("/api/v1/ai/diagnosis")
@RequiredArgsConstructor
public class AiDiagnosisController {

    private final AiDiagnosisService aiDiagnosisService;

    /**
     * AI病虫害诊断（支持图片上传和文字描述）
     * 请求格式：multipart/form-data
     * 参数：image(图片文件，可选), description(症状描述文本，必填), plotId(地块ID，可选)
     */
    @Operation(summary = "AI病虫害诊断")
    @PostMapping(consumes = "multipart/form-data")
    public Result<AiDiagnosisRecord> diagnose(
            @RequestParam(required = false) MultipartFile image,
            @RequestParam String description,
            @RequestParam(required = false) Long plotId) {
        if (description == null || description.isBlank()) {
            return Result.error("请描述作物症状");
        }
        // 简化处理：生成模拟图片URL
        String imageUrl = null;
        if (image != null && !image.isEmpty()) {
            imageUrl = "/uploads/diagnosis/" + System.currentTimeMillis() + "_" + image.getOriginalFilename();
        }
        // 从请求上下文中获取用户ID（简化处理，使用默认值1）
        Long userId = 1L;
        return Result.success("诊断完成", aiDiagnosisService.diagnose(userId, plotId, imageUrl, description));
    }

    /**
     * 查询诊断历史（分页）
     */
    @Operation(summary = "查询诊断历史")
    @GetMapping("/history")
    public Result<Page<AiDiagnosisRecord>> history(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.data(aiDiagnosisService.history(page, size, null));
    }
}
