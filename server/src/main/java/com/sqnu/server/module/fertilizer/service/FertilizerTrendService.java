package com.sqnu.server.module.fertilizer.service;

import com.sqnu.server.module.fertilizer.entity.FertilizerProduct;
import com.sqnu.server.module.fertilizer.repository.FertilizerProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 肥料趋势分析服务
 */
@Service
@RequiredArgsConstructor
public class FertilizerTrendService {

    private final FertilizerProductRepository productRepository;

    /**
     * 获取年度登记趋势分析
     * 按年份统计产品登记数量、各省分布、品类分布
     */
    public Map<String, Object> getAnnualTrend(Integer startYear, Integer endYear) {
        List<Object[]> yearCounts = productRepository.countByIssueYear();
        List<Object[]> yearProvinceCounts = productRepository.countByIssueYearAndProvince();
        List<Object[]> categoryYearCounts = productRepository.countByCategoryAndYear();

        // 按年份统计
        List<Map<String, Object>> yearlyData = new ArrayList<>();
        Map<Integer, Long> yearCountMap = new LinkedHashMap<>();

        for (Object[] row : yearCounts) {
            Integer year = ((Number) row[0]).intValue();
            Long count = ((Number) row[1]).longValue();
            if ((startYear == null || year >= startYear) && (endYear == null || year <= endYear)) {
                yearCountMap.put(year, count);
            }
        }

        for (Map.Entry<Integer, Long> entry : yearCountMap.entrySet()) {
            Map<String, Object> yearData = new LinkedHashMap<>();
            yearData.put("year", entry.getKey());
            yearData.put("count", entry.getValue());
            yearlyData.add(yearData);
        }

        // 按省份统计（指定年份范围内）
        Map<String, Long> provinceCountMap = new LinkedHashMap<>();
        for (Object[] row : yearProvinceCounts) {
            Integer year = ((Number) row[0]).intValue();
            if ((startYear == null || year >= startYear) && (endYear == null || year <= endYear)) {
                String province = (String) row[1];
                Long count = ((Number) row[2]).longValue();
                provinceCountMap.merge(province, count, Long::sum);
            }
        }

        // 按类别统计（指定年份范围内）
        Map<String, List<Map<String, Object>>> categoryTrend = new LinkedHashMap<>();
        for (Object[] row : categoryYearCounts) {
            String category = (String) row[0];
            Integer year = ((Number) row[1]).intValue();
            if ((startYear == null || year >= startYear) && (endYear == null || year <= endYear)) {
                Long count = ((Number) row[2]).longValue();
                categoryTrend.computeIfAbsent(category, k -> new ArrayList<>())
                        .add(Map.of("year", year, "count", count));
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("yearly", yearlyData);
        result.put("provinceDistribution", provinceCountMap);
        result.put("categoryTrend", categoryTrend);
        return result;
    }

    /**
     * 获取省份产品数量排名
     */
    public Map<String, Object> getProvinceRanking() {
        List<Object[]> provinceCounts = productRepository.countByProvinceGroup();

        List<Map<String, Object>> ranking = new ArrayList<>();
        for (Object[] row : provinceCounts) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("province", row[0]);
            item.put("count", row[1]);
            ranking.add(item);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("ranking", ranking);
        result.put("totalProvinces", ranking.size());
        return result;
    }

    /**
     * 获取有效期分析（即将过期产品统计）
     */
    public Map<String, Object> getValidityAnalysis() {
        LocalDate now = LocalDate.now();
        LocalDate threeMonthsLater = now.plusMonths(3);
        LocalDate sixMonthsLater = now.plusMonths(6);
        LocalDate oneYearLater = now.plusYears(1);

        // 已过期的产品
        List<FertilizerProduct> expired = productRepository.findExpiringSoon(LocalDate.of(2000, 1, 1), now.minusDays(1));

        // 3个月内即将过期
        List<FertilizerProduct> expiring3Months = productRepository.findExpiringSoon(now, threeMonthsLater);

        // 6个月内即将过期
        List<FertilizerProduct> expiring6Months = productRepository.findExpiringSoon(now, sixMonthsLater);

        // 1年内即将过期
        List<FertilizerProduct> expiring1Year = productRepository.findExpiringSoon(now, oneYearLater);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("expiredCount", expired.size());
        result.put("expiring3MonthsCount", expiring3Months.size());
        result.put("expiring6MonthsCount", expiring6Months.size());
        result.put("expiring1YearCount", expiring1Year.size());

        // 按省份统计即将过期产品
        Map<String, Long> provinceExpiring = expiring1Year.stream()
                .filter(p -> p.getProvince() != null)
                .collect(Collectors.groupingBy(FertilizerProduct::getProvince, Collectors.counting()));
        result.put("provinceExpiringCount", provinceExpiring);

        return result;
    }

    /**
     * 获取2021年10月1日之后仍有效的有机肥产品列表
     */
    public List<FertilizerProduct> getValidOrganicProducts() {
        LocalDate validAfter = LocalDate.of(2021, 10, 1);
        return productRepository.findValidByCategory("有机肥", validAfter);
    }
}
