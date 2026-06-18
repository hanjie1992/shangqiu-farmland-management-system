package com.sqnu.server.module.farmland.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.farmland.dto.FarmlandPlotDTO;
import com.sqnu.server.module.farmland.entity.FarmlandPlot;
import com.sqnu.server.module.farmland.repository.FarmlandPlotRepository;
import com.sqnu.server.module.farmland.service.FarmlandPlotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 农田地块控制器
 */
@Tag(name = "农田地块管理", description = "农田地块的增删改查及地图展示接口")
@RestController
@RequestMapping("/api/v1/farmland/plot")
@RequiredArgsConstructor
public class FarmlandPlotController {

    private final FarmlandPlotService farmlandPlotService;
    private final FarmlandPlotRepository farmlandPlotRepository;

    /**
     * 获取各区县耕地面积统计数据
     */
    @Operation(summary = "获取各区县耕地面积统计")
    @GetMapping("/district-stats")
    public Result<List<Map<String, Object>>> getDistrictStats() {
        List<FarmlandPlot> allPlots = farmlandPlotRepository.findAll();
        // 区县映射: districtCode -> {name, area, plotCount, highStandardArea}
        Map<String, String> districtNames = new LinkedHashMap<>();
        districtNames.put("411402", "梁园区");
        districtNames.put("411403", "睢阳区");
        districtNames.put("411421", "民权县");
        districtNames.put("411422", "睢县");
        districtNames.put("411423", "宁陵县");
        districtNames.put("411424", "柘城县");
        districtNames.put("411425", "虞城县");
        districtNames.put("411426", "夏邑县");
        districtNames.put("411481", "永城市");

        Map<String, Map<String, Object>> statsMap = new LinkedHashMap<>();
        for (String code : districtNames.keySet()) {
            Map<String, Object> stat = new LinkedHashMap<>();
            stat.put("districtCode", code);
            stat.put("districtName", districtNames.get(code));
            stat.put("totalArea", 0.0);
            stat.put("plotCount", 0L);
            stat.put("highStandardArea", 0.0);
            stat.put("avgQuality", 0.0);
            statsMap.put(code, stat);
        }

        for (FarmlandPlot plot : allPlots) {
            String code = plot.getDistrictCode();
            if (code != null && statsMap.containsKey(code)) {
                Map<String, Object> stat = statsMap.get(code);
                double area = plot.getArea() != null ? plot.getArea().doubleValue() : 0;
                stat.put("totalArea", ((Double) stat.get("totalArea")) + area);
                stat.put("plotCount", ((Long) stat.get("plotCount")) + 1);
                if (plot.getIsHighStandard() != null && plot.getIsHighStandard() == 1) {
                    stat.put("highStandardArea", ((Double) stat.get("highStandardArea")) + area);
                }
            }
        }
        // 计算平均质量等级
        for (String code : statsMap.keySet()) {
            List<FarmlandPlot> districtPlots = allPlots.stream()
                .filter(p -> code.equals(p.getDistrictCode()) && p.getQualityGrade() != null)
                .toList();
            if (!districtPlots.isEmpty()) {
                double avgQ = districtPlots.stream().mapToInt(FarmlandPlot::getQualityGrade).average().orElse(0);
                statsMap.get(code).put("avgQuality", Math.round(avgQ * 10.0) / 10.0);
            }
        }
        return Result.data(new ArrayList<>(statsMap.values()));
    }

    /**
     * 分页查询农田地块
     *
     * @param page         页码，默认1
     * @param size         每页条数，默认10
     * @param keyword      搜索关键词
     * @param landType     土地类型
     * @param districtCode 行政区划代码
     */
    @Operation(summary = "分页查询农田地块")
    @GetMapping("/page")
    public Result<Page<FarmlandPlot>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String landType,
            @RequestParam(required = false) String districtCode) {
        return Result.data(farmlandPlotService.page(page, size, keyword, landType, districtCode));
    }

    /**
     * 获取地图展示数据（所有地块的GeoJSON简洁信息）
     */
    @Operation(summary = "获取地图展示数据")
    @GetMapping("/map-data")
    public Result<List<Map<String, Object>>> getMapData() {
        return Result.data(farmlandPlotService.getMapData());
    }

    /**
     * 根据ID查询地块详情
     */
    @Operation(summary = "根据ID查询地块详情")
    @GetMapping("/{id}")
    public Result<FarmlandPlot> getById(@PathVariable Long id) {
        FarmlandPlot plot = farmlandPlotService.getById(id);
        if (plot == null) {
            return Result.error("地块不存在");
        }
        return Result.data(plot);
    }

    /**
     * 新增农田地块
     */
    @Operation(summary = "新增农田地块")
    @PostMapping
    public Result<FarmlandPlot> create(@Valid @RequestBody FarmlandPlotDTO dto) {
        return Result.success("新增成功", farmlandPlotService.create(dto));
    }

    /**
     * 更新农田地块
     */
    @Operation(summary = "更新农田地块")
    @PutMapping("/{id}")
    public Result<FarmlandPlot> update(@PathVariable Long id, @Valid @RequestBody FarmlandPlotDTO dto) {
        FarmlandPlot plot = farmlandPlotService.update(id, dto);
        if (plot == null) {
            return Result.error("地块不存在");
        }
        return Result.success("更新成功", plot);
    }

    /**
     * 删除农田地块（逻辑删除）
     */
    @Operation(summary = "删除农田地块")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        farmlandPlotService.delete(id);
        return Result.success("删除成功");
    }
}
