package com.sqnu.server.module.fertilizer.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.fertilizer.dto.ClusterAnalysisDTO;
import com.sqnu.server.module.fertilizer.dto.NutrientStatDTO;
import com.sqnu.server.module.fertilizer.service.FertilizerNutrientService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 肥料养分分析控制器
 */
@RestController
@RequestMapping("/api/v1/fertilizer/nutrient")
@RequiredArgsConstructor
public class FertilizerNutrientController {

    private final FertilizerNutrientService nutrientService;

    /**
     * 获取产品形态分布统计
     */
    @GetMapping("/distribution")
    public Result<List<NutrientStatDTO>> distribution() {
        return Result.data(nutrientService.getProductTypeDistribution());
    }

    /**
     * 获取NPK综合统计信息（最小值、最大值、平均值、标准差）
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        return Result.data(nutrientService.getNPKStatistics());
    }

    /**
     * 获取复合肥养分区间分布（10个分组）
     */
    @GetMapping("/compound-groups")
    public Result<List<NutrientStatDTO>> compoundGroups() {
        return Result.data(nutrientService.getCompoundGroupDistribution());
    }

    /**
     * 获取有机肥养分与有机质交叉分布分析
     */
    @GetMapping("/organic-groups")
    public Result<List<NutrientStatDTO>> organicGroups() {
        return Result.data(nutrientService.getOrganicCrossDistribution());
    }

    /**
     * 获取K-Means聚类分析结果（4个聚类）
     */
    @GetMapping("/clusters")
    public Result<List<ClusterAnalysisDTO>> clusters() {
        return Result.data(nutrientService.getClusterAnalysis());
    }
}
