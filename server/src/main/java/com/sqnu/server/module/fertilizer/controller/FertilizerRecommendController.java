package com.sqnu.server.module.fertilizer.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.fertilizer.dto.FertilizerRecommendDTO;
import com.sqnu.server.module.fertilizer.entity.FertilizerRecommendation;
import com.sqnu.server.module.fertilizer.service.FertilizerRecommendService;
import com.sqnu.server.security.LoginUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * 肥料智能推荐控制器
 */
@RestController
@RequestMapping("/api/v1/fertilizer/recommend")
@RequiredArgsConstructor
public class FertilizerRecommendController {

    private final FertilizerRecommendService recommendService;

    /**
     * AI智能肥料推荐
     * 根据土壤养分、作物类型和目标产量，生成肥料施用方案
     */
    @PostMapping
    public Result<FertilizerRecommendation> recommend(@Valid @RequestBody FertilizerRecommendDTO dto) {
        FertilizerRecommendation result = recommendService.recommend(dto);
        return Result.success("推荐成功", result);
    }

    /**
     * 查询当前用户的历史推荐记录（分页）
     */
    @GetMapping("/history")
    public Result<Page<FertilizerRecommendation>> history(@RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "20") int size) {
        Long userId = getCurrentUserId();
        return Result.data(recommendService.history(page, size, userId));
    }

    /**
     * 根据ID获取推荐详情
     */
    @GetMapping("/{id}")
    public Result<FertilizerRecommendation> getById(@PathVariable Long id) {
        return Result.data(recommendService.getById(id));
    }

    /**
     * 从SecurityContext获取当前登录用户ID
     */
    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof LoginUser loginUser) {
            return loginUser.getUser().getId();
        }
        return 1L; // 默认管理员
    }
}
