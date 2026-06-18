package com.sqnu.server.module.fertilizer.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.fertilizer.entity.FertilizerProduct;
import com.sqnu.server.module.fertilizer.service.FertilizerTrendService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 肥料趋势分析控制器
 */
@RestController
@RequestMapping("/api/v1/fertilizer/trend")
@RequiredArgsConstructor
public class FertilizerTrendController {

    private final FertilizerTrendService trendService;

    /**
     * 获取年度登记趋势分析
     */
    @GetMapping("/annual")
    public Result<Map<String, Object>> annualTrend(@RequestParam(required = false) Integer startYear,
                                                    @RequestParam(required = false) Integer endYear) {
        return Result.data(trendService.getAnnualTrend(startYear, endYear));
    }

    /**
     * 获取省份产品数量排名
     */
    @GetMapping("/province-ranking")
    public Result<Map<String, Object>> provinceRanking() {
        return Result.data(trendService.getProvinceRanking());
    }

    /**
     * 获取有效期分析（即将过期产品统计）
     */
    @GetMapping("/validity")
    public Result<Map<String, Object>> validity() {
        return Result.data(trendService.getValidityAnalysis());
    }
}
