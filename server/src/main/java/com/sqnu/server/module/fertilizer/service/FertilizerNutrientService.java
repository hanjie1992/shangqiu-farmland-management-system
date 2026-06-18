package com.sqnu.server.module.fertilizer.service;

import com.sqnu.server.module.fertilizer.dto.ClusterAnalysisDTO;
import com.sqnu.server.module.fertilizer.dto.NutrientStatDTO;
import com.sqnu.server.module.fertilizer.entity.FertilizerProduct;
import com.sqnu.server.module.fertilizer.repository.FertilizerProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 肥料养分分析服务
 */
@Service
@RequiredArgsConstructor
public class FertilizerNutrientService {

    private final FertilizerProductRepository productRepository;

    /**
     * 获取产品形态分布统计
     */
    public List<NutrientStatDTO> getProductTypeDistribution() {
        List<FertilizerProduct> all = productRepository.findAll((Specification<FertilizerProduct>) (root, query, cb) ->
                cb.equal(root.get("deleted"), 0));

        Map<String, List<FertilizerProduct>> grouped = all.stream()
                .filter(p -> p.getProductForm() != null)
                .collect(Collectors.groupingBy(FertilizerProduct::getProductForm));

        List<NutrientStatDTO> result = new ArrayList<>();
        for (Map.Entry<String, List<FertilizerProduct>> entry : grouped.entrySet()) {
            List<FertilizerProduct> list = entry.getValue();
            NutrientStatDTO dto = new NutrientStatDTO();
            dto.setGroup(entry.getKey());
            dto.setCount((long) list.size());
            dto.setAvgN(avgBigDecimal(list.stream().map(FertilizerProduct::getNPct).filter(Objects::nonNull).toList()));
            dto.setAvgP(avgBigDecimal(list.stream().map(FertilizerProduct::getP2o5Pct).filter(Objects::nonNull).toList()));
            dto.setAvgK(avgBigDecimal(list.stream().map(FertilizerProduct::getK2oPct).filter(Objects::nonNull).toList()));
            dto.setAvgInorganic(avgBigDecimal(list.stream().map(FertilizerProduct::getTotalInorganicPct).filter(Objects::nonNull).toList()));
            dto.setAvgOrganic(avgBigDecimal(list.stream().map(FertilizerProduct::getOrganicMatterPct).filter(Objects::nonNull).toList()));
            result.add(dto);
        }
        return result;
    }

    /**
     * 获取NPK综合统计信息（最小值、最大值、平均值、标准差）
     */
    public Map<String, Object> getNPKStatistics() {
        List<FertilizerProduct> all = productRepository.findAll((Specification<FertilizerProduct>) (root, query, cb) ->
                cb.equal(root.get("deleted"), 0));

        Map<String, Object> stats = new LinkedHashMap<>();

        // N统计
        List<BigDecimal> nList = all.stream().map(FertilizerProduct::getNPct).filter(Objects::nonNull).toList();
        stats.put("n", buildStatMap(nList));

        // P统计
        List<BigDecimal> pList = all.stream().map(FertilizerProduct::getP2o5Pct).filter(Objects::nonNull).toList();
        stats.put("p", buildStatMap(pList));

        // K统计
        List<BigDecimal> kList = all.stream().map(FertilizerProduct::getK2oPct).filter(Objects::nonNull).toList();
        stats.put("k", buildStatMap(kList));

        // 无机养分统计
        List<BigDecimal> inorgList = all.stream().map(FertilizerProduct::getTotalInorganicPct).filter(Objects::nonNull).toList();
        stats.put("inorganic", buildStatMap(inorgList));

        // 有机质统计
        List<BigDecimal> orgList = all.stream().map(FertilizerProduct::getOrganicMatterPct).filter(Objects::nonNull).toList();
        stats.put("organic", buildStatMap(orgList));

        stats.put("totalProducts", all.size());

        return stats;
    }

    /**
     * 构建单个指标的统计信息
     */
    private Map<String, Object> buildStatMap(List<BigDecimal> values) {
        Map<String, Object> map = new LinkedHashMap<>();
        if (values.isEmpty()) {
            map.put("min", BigDecimal.ZERO);
            map.put("max", BigDecimal.ZERO);
            map.put("avg", BigDecimal.ZERO);
            map.put("stddev", BigDecimal.ZERO);
            map.put("count", 0);
            return map;
        }

        BigDecimal min = values.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal max = values.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal avg = avgBigDecimal(values);
        BigDecimal stddev = calcStdDev(values, avg);

        map.put("min", min);
        map.put("max", max);
        map.put("avg", avg);
        map.put("stddev", stddev);
        map.put("count", values.size());
        return map;
    }

    /**
     * 获取复合肥养分区间分布（10个分组）
     */
    public List<NutrientStatDTO> getCompoundGroupDistribution() {
        List<FertilizerProduct> all = productRepository.findAll((Specification<FertilizerProduct>) (root, query, cb) ->
                cb.and(cb.equal(root.get("deleted"), 0), cb.equal(root.get("categoryLabel"), "复合肥")));

        // 取总无机养分的最大最小值
        List<BigDecimal> inorganicList = all.stream()
                .map(FertilizerProduct::getTotalInorganicPct)
                .filter(Objects::nonNull)
                .sorted()
                .toList();

        if (inorganicList.isEmpty()) {
            return List.of();
        }

        BigDecimal min = inorganicList.get(0);
        BigDecimal max = inorganicList.get(inorganicList.size() - 1);
        BigDecimal range = max.subtract(min);
        BigDecimal step = range.divide(BigDecimal.TEN, 3, RoundingMode.HALF_UP);

        List<NutrientStatDTO> result = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            BigDecimal lower = min.add(step.multiply(BigDecimal.valueOf(i)));
            BigDecimal upper = i == 9 ? max.add(BigDecimal.valueOf(0.001)) : min.add(step.multiply(BigDecimal.valueOf(i + 1)));

            List<FertilizerProduct> group = all.stream()
                    .filter(p -> p.getTotalInorganicPct() != null
                            && p.getTotalInorganicPct().compareTo(lower) >= 0
                            && p.getTotalInorganicPct().compareTo(upper) < 0)
                    .toList();

            NutrientStatDTO dto = new NutrientStatDTO();
            dto.setGroup(String.format("%.1f~%.1f", lower, upper));
            dto.setCount((long) group.size());
            dto.setAvgN(avgBigDecimal(group.stream().map(FertilizerProduct::getNPct).filter(Objects::nonNull).toList()));
            dto.setAvgP(avgBigDecimal(group.stream().map(FertilizerProduct::getP2o5Pct).filter(Objects::nonNull).toList()));
            dto.setAvgK(avgBigDecimal(group.stream().map(FertilizerProduct::getK2oPct).filter(Objects::nonNull).toList()));
            dto.setAvgInorganic(avgBigDecimal(group.stream().map(FertilizerProduct::getTotalInorganicPct).filter(Objects::nonNull).toList()));
            dto.setAvgOrganic(avgBigDecimal(group.stream().map(FertilizerProduct::getOrganicMatterPct).filter(Objects::nonNull).toList()));
            result.add(dto);
        }
        return result;
    }

    /**
     * 获取有机肥养分与有机质交叉分布分析
     */
    public List<NutrientStatDTO> getOrganicCrossDistribution() {
        List<FertilizerProduct> all = productRepository.findAll((Specification<FertilizerProduct>) (root, query, cb) ->
                cb.and(cb.equal(root.get("deleted"), 0), cb.equal(root.get("categoryLabel"), "有机肥")));

        // 按有机质含量分组
        BigDecimal[] thresholds = {BigDecimal.ZERO, BigDecimal.valueOf(5), BigDecimal.valueOf(10),
                BigDecimal.valueOf(20), BigDecimal.valueOf(30), BigDecimal.valueOf(40), BigDecimal.valueOf(100)};
        String[] labels = {"0~5%", "5~10%", "10~20%", "20~30%", "30~40%", "40%以上"};

        List<NutrientStatDTO> result = new ArrayList<>();
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            List<FertilizerProduct> group = all.stream()
                    .filter(p -> p.getOrganicMatterPct() != null
                            && p.getOrganicMatterPct().compareTo(thresholds[idx]) >= 0
                            && p.getOrganicMatterPct().compareTo(thresholds[idx + 1]) < 0)
                    .toList();

            NutrientStatDTO dto = new NutrientStatDTO();
            dto.setGroup(labels[idx]);
            dto.setCount((long) group.size());
            dto.setAvgN(avgBigDecimal(group.stream().map(FertilizerProduct::getNPct).filter(Objects::nonNull).toList()));
            dto.setAvgP(avgBigDecimal(group.stream().map(FertilizerProduct::getP2o5Pct).filter(Objects::nonNull).toList()));
            dto.setAvgK(avgBigDecimal(group.stream().map(FertilizerProduct::getK2oPct).filter(Objects::nonNull).toList()));
            dto.setAvgInorganic(avgBigDecimal(group.stream().map(FertilizerProduct::getTotalInorganicPct).filter(Objects::nonNull).toList()));
            dto.setAvgOrganic(avgBigDecimal(group.stream().map(FertilizerProduct::getOrganicMatterPct).filter(Objects::nonNull).toList()));
            result.add(dto);
        }
        return result;
    }

    /**
     * K-Means聚类分析（4个聚类）
     * 基于N、P、K三个维度进行K-Means聚类
     */
    public List<ClusterAnalysisDTO> getClusterAnalysis() {
        List<FertilizerProduct> all = productRepository.findAll((Specification<FertilizerProduct>) (root, query, cb) ->
                cb.equal(root.get("deleted"), 0));

        // 筛选出N、P、K数据完整的产品
        List<FertilizerProduct> validProducts = all.stream()
                .filter(p -> p.getNPct() != null && p.getP2o5Pct() != null && p.getK2oPct() != null)
                .toList();

        if (validProducts.isEmpty()) {
            return List.of();
        }

        int k = 4;
        int maxIterations = 100;

        // 初始化质心（随机选择k个点）
        Random random = new Random(42); // 固定种子保证可重复
        List<double[]> centroids = new ArrayList<>();
        List<double[]> points = validProducts.stream()
                .map(p -> new double[]{p.getNPct().doubleValue(), p.getP2o5Pct().doubleValue(), p.getK2oPct().doubleValue()})
                .toList();

        // 使用K-Means++初始化
        int firstIdx = random.nextInt(points.size());
        centroids.add(points.get(firstIdx).clone());

        for (int i = 1; i < k; i++) {
            double[] distances = new double[points.size()];
            double totalDist = 0;
            for (int j = 0; j < points.size(); j++) {
                double minDist = Double.MAX_VALUE;
                for (double[] centroid : centroids) {
                    double dist = euclideanDist(points.get(j), centroid);
                    if (dist < minDist) minDist = dist;
                }
                distances[j] = minDist * minDist;
                totalDist += distances[j];
            }
            double r = random.nextDouble() * totalDist;
            double cumulative = 0;
            int selected = 0;
            for (int j = 0; j < distances.length; j++) {
                cumulative += distances[j];
                if (cumulative >= r) {
                    selected = j;
                    break;
                }
            }
            centroids.add(points.get(selected).clone());
        }

        // 迭代更新
        int[] assignments = new int[points.size()];
        for (int iter = 0; iter < maxIterations; iter++) {
            boolean changed = false;
            // 分配点到最近的质心
            for (int i = 0; i < points.size(); i++) {
                int nearest = 0;
                double minDist = euclideanDist(points.get(i), centroids.get(0));
                for (int j = 1; j < k; j++) {
                    double dist = euclideanDist(points.get(i), centroids.get(j));
                    if (dist < minDist) {
                        minDist = dist;
                        nearest = j;
                    }
                }
                if (assignments[i] != nearest) {
                    assignments[i] = nearest;
                    changed = true;
                }
            }
            if (!changed) break;

            // 更新质心
            for (int j = 0; j < k; j++) {
                double[] sum = new double[3];
                int count = 0;
                for (int i = 0; i < points.size(); i++) {
                    if (assignments[i] == j) {
                        double[] p = points.get(i);
                        sum[0] += p[0];
                        sum[1] += p[1];
                        sum[2] += p[2];
                        count++;
                    }
                }
                if (count > 0) {
                    centroids.get(j)[0] = sum[0] / count;
                    centroids.get(j)[1] = sum[1] / count;
                    centroids.get(j)[2] = sum[2] / count;
                }
            }
        }

        // 按聚类计算统计信息
        List<ClusterAnalysisDTO> result = new ArrayList<>();
        for (int j = 0; j < k; j++) {
            int clusterId = j;
            List<FertilizerProduct> clusterProducts = new ArrayList<>();
            for (int i = 0; i < points.size(); i++) {
                if (assignments[i] == j) {
                    clusterProducts.add(validProducts.get(i));
                }
            }

            ClusterAnalysisDTO dto = new ClusterAnalysisDTO();
            dto.setClusterLabel(j);
            dto.setCount((long) clusterProducts.size());
            dto.setAvgN(avgBigDecimal(clusterProducts.stream().map(FertilizerProduct::getNPct).toList()));
            dto.setAvgP(avgBigDecimal(clusterProducts.stream().map(FertilizerProduct::getP2o5Pct).toList()));
            dto.setAvgK(avgBigDecimal(clusterProducts.stream().map(FertilizerProduct::getK2oPct).toList()));
            result.add(dto);
        }

        return result;
    }

    /**
     * 计算欧几里得距离
     */
    private double euclideanDist(double[] a, double[] b) {
        double sum = 0;
        for (int i = 0; i < a.length; i++) {
            double diff = a[i] - b[i];
            sum += diff * diff;
        }
        return Math.sqrt(sum);
    }

    /**
     * 计算平均值
     */
    private BigDecimal avgBigDecimal(List<BigDecimal> list) {
        if (list == null || list.isEmpty()) return BigDecimal.ZERO;
        BigDecimal sum = list.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(list.size()), 3, RoundingMode.HALF_UP);
    }

    /**
     * 计算标准差
     */
    private BigDecimal calcStdDev(List<BigDecimal> values, BigDecimal avg) {
        if (values == null || values.size() < 2) return BigDecimal.ZERO;
        double avgDouble = avg.doubleValue();
        double sumSq = values.stream()
                .mapToDouble(v -> Math.pow(v.doubleValue() - avgDouble, 2))
                .sum();
        double variance = sumSq / (values.size() - 1);
        return BigDecimal.valueOf(Math.sqrt(variance)).setScale(3, RoundingMode.HALF_UP);
    }
}
