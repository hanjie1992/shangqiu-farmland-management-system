package com.sqnu.server.module.fertilizer.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sqnu.server.module.fertilizer.dto.FertilizerRecommendDTO;
import com.sqnu.server.module.fertilizer.entity.FertilizerProduct;
import com.sqnu.server.module.fertilizer.entity.FertilizerRecommendation;
import com.sqnu.server.module.fertilizer.repository.FertilizerProductRepository;
import com.sqnu.server.module.fertilizer.repository.FertilizerRecommendationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 肥料智能推荐服务
 * 根据土壤养分、作物类型和目标产量，计算所需N-P-K用量，匹配数据库中的肥料产品
 */
@Service
@RequiredArgsConstructor
public class FertilizerRecommendService {

    private final FertilizerProductRepository productRepository;
    private final FertilizerRecommendationRepository recommendationRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 作物需肥参数（每生产100kg经济产量所需纯养分kg数）
     * key: 作物类型, value: [N, P2O5, K2O]
     */
    private static final Map<String, double[]> CROP_NUTRIENT_DEMAND = new HashMap<>();
    static {
        CROP_NUTRIENT_DEMAND.put("冬小麦", new double[]{3.0, 1.2, 2.5});
        CROP_NUTRIENT_DEMAND.put("夏玉米", new double[]{2.6, 0.9, 2.1});
        CROP_NUTRIENT_DEMAND.put("水稻", new double[]{2.4, 1.1, 2.8});
        CROP_NUTRIENT_DEMAND.put("大豆", new double[]{7.2, 1.8, 4.0});
        CROP_NUTRIENT_DEMAND.put("棉花", new double[]{5.0, 1.8, 4.0});
        CROP_NUTRIENT_DEMAND.put("花生", new double[]{6.8, 1.3, 3.8});
        CROP_NUTRIENT_DEMAND.put("油菜", new double[]{5.8, 2.5, 4.3});
        CROP_NUTRIENT_DEMAND.put("马铃薯", new double[]{0.5, 0.2, 1.2});
        CROP_NUTRIENT_DEMAND.put("番茄", new double[]{0.35, 0.15, 0.55});
        CROP_NUTRIENT_DEMAND.put("黄瓜", new double[]{0.3, 0.12, 0.4});
    }

    /**
     * 肥料利用率（按作物类型）
     */
    private static final Map<String, double[]> FERTILIZER_USE_EFFICIENCY = new HashMap<>();
    static {
        FERTILIZER_USE_EFFICIENCY.put("冬小麦", new double[]{0.35, 0.20, 0.50});
        FERTILIZER_USE_EFFICIENCY.put("夏玉米", new double[]{0.33, 0.18, 0.48});
        FERTILIZER_USE_EFFICIENCY.put("水稻", new double[]{0.35, 0.20, 0.50});
        FERTILIZER_USE_EFFICIENCY.put("大豆", new double[]{0.40, 0.20, 0.45});
        FERTILIZER_USE_EFFICIENCY.put("棉花", new double[]{0.35, 0.20, 0.50});
        FERTILIZER_USE_EFFICIENCY.put("花生", new double[]{0.35, 0.20, 0.48});
        FERTILIZER_USE_EFFICIENCY.put("油菜", new double[]{0.35, 0.20, 0.45});
        FERTILIZER_USE_EFFICIENCY.put("马铃薯", new double[]{0.35, 0.20, 0.50});
        FERTILIZER_USE_EFFICIENCY.put("番茄", new double[]{0.35, 0.20, 0.50});
        FERTILIZER_USE_EFFICIENCY.put("黄瓜", new double[]{0.35, 0.20, 0.50});
    }

    /**
     * AI智能推荐肥料方案
     * 1. 计算目标产量下的养分需求量
     * 2. 减去土壤中可供给的养分量
     * 3. 考虑肥料利用率，计算实际需施用养分量
     * 4. 从数据库匹配复合肥和单质肥料
     * 5. 生成基肥和追肥方案
     */
    @Transactional
    public FertilizerRecommendation recommend(FertilizerRecommendDTO dto) {
        // 获取作物需肥参数
        double[] demand = CROP_NUTRIENT_DEMAND.getOrDefault(dto.getCropType(), new double[]{2.5, 1.0, 2.0});
        double[] efficiency = FERTILIZER_USE_EFFICIENCY.getOrDefault(dto.getCropType(), new double[]{0.35, 0.20, 0.50});

        // 计算生产目标产量所需的总养分量（kg/亩）
        double yieldTonsPerMu = dto.getTargetYield().doubleValue() / 100.0;
        double requiredN = demand[0] * yieldTonsPerMu;
        double requiredP = demand[1] * yieldTonsPerMu;
        double requiredK = demand[2] * yieldTonsPerMu;

        // 减去土壤可供给的养分量（土壤测试值单位转换，假设g/kg到kg/亩，耕层土重约150吨/亩）
        double soilAvailableN = dto.getSoilN().doubleValue() * 150.0 * 0.5; // 土壤碱解氮利用率约50%
        double soilAvailableP = dto.getSoilP().doubleValue() * 150.0 * 0.85; // 土壤有效磷利用率约85%
        double soilAvailableK = dto.getSoilK().doubleValue() * 150.0 * 0.5; // 土壤速效钾利用率约50%

        double shortageN = Math.max(0, requiredN - soilAvailableN);
        double shortageP = Math.max(0, requiredP - soilAvailableP);
        double shortageK = Math.max(0, requiredK - soilAvailableK);

        // 考虑肥料利用率，计算实际需施用的养分量
        double applyN = shortageN / efficiency[0];
        double applyP = shortageP / efficiency[1];
        double applyK = shortageK / efficiency[2];

        // 从数据库获取所有有效产品
        List<FertilizerProduct> allProducts = productRepository.findAll(
                (root, query, cb) -> cb.and(cb.equal(root.get("deleted"), 0), cb.equal(root.get("status"), 1))
        );

        // 筛选出N、P、K数据完整的产品
        List<FertilizerProduct> validProducts = allProducts.stream()
                .filter(p -> p.getNPct() != null && p.getP2o5Pct() != null && p.getK2oPct() != null)
                .toList();

        // 匹配推荐产品：计算每种产品的NPK与需求NPK的匹配度
        List<Map<String, Object>> recommendedList = new ArrayList<>();
        double matchN = Math.max(applyN, 0.1);
        double matchP = Math.max(applyP, 0.1);
        double matchK = Math.max(applyK, 0.1);

        for (FertilizerProduct product : validProducts) {
            double pN = product.getNPct().doubleValue();
            double pP = product.getP2o5Pct().doubleValue();
            double pK = product.getK2oPct().doubleValue();

            // 计算NPK比例与需求比例的距离（余弦相似度）
            double dotProduct = pN * matchN + pP * matchP + pK * matchK;
            double normP = Math.sqrt(pN * pN + pP * pP + pK * pK);
            double normD = Math.sqrt(matchN * matchN + matchP * matchP + matchK * matchK);
            double similarity = (normP > 0 && normD > 0) ? dotProduct / (normP * normD) : 0;

            // 计算推荐施用量（以50kg/亩为基准）
            double dosage = 40.0; // 默认每亩40kg
            double costPerMu = estimateProductCost(product) * dosage;

            if (similarity > 0.5) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("productId", product.getId());
                item.put("productName", product.getProductName());
                item.put("companyName", product.getCompanyName());
                item.put("nPct", product.getNPct());
                item.put("p2o5Pct", product.getP2o5Pct());
                item.put("k2oPct", product.getK2oPct());
                item.put("matchScore", BigDecimal.valueOf(similarity).setScale(4, RoundingMode.HALF_UP));
                item.put("recommendedDosageKg", BigDecimal.valueOf(dosage).setScale(1, RoundingMode.HALF_UP));
                item.put("estimatedCostPerMu", BigDecimal.valueOf(costPerMu).setScale(2, RoundingMode.HALF_UP));
                recommendedList.add(item);
            }
        }

        // 按匹配度排序，取前5个
        recommendedList.sort((a, b) -> {
            BigDecimal sa = (BigDecimal) a.get("matchScore");
            BigDecimal sb = (BigDecimal) b.get("matchScore");
            return sb.compareTo(sa);
        });
        if (recommendedList.size() > 5) {
            recommendedList = recommendedList.subList(0, 5);
        }

        // 生成基肥和追肥建议
        StringBuilder baseFert = new StringBuilder();
        StringBuilder topDress = new StringBuilder();
        if (!recommendedList.isEmpty()) {
            Map<String, Object> top = recommendedList.get(0);
            baseFert.append("基肥推荐：").append(top.get("productName"))
                    .append(" ").append(top.get("recommendedDosageKg")).append("kg/亩（")
                    .append(top.get("companyName")).append("）");
            if (recommendedList.size() > 1) {
                Map<String, Object> second = recommendedList.get(1);
                topDress.append("追肥推荐：").append(second.get("productName"))
                        .append(" ").append(second.get("recommendedDosageKg")).append("kg/亩（")
                        .append(second.get("companyName")).append("）");
            }
        }

        // 计算总成本
        BigDecimal totalCost = recommendedList.stream()
                .map(m -> (BigDecimal) m.get("estimatedCostPerMu"))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 构建推荐记录
        FertilizerRecommendation record = new FertilizerRecommendation();
        record.setFarmlandId(dto.getFarmlandId());
        record.setCropType(dto.getCropType());
        record.setTargetYield(dto.getTargetYield());
        record.setSoilN(dto.getSoilN());
        record.setSoilP(dto.getSoilP());
        record.setSoilK(dto.getSoilK());
        record.setSoilOrganic(dto.getSoilOrganic());
        record.setBaseFertilizer(baseFert.toString());
        record.setTopDressing(topDress.toString());
        record.setTotalCost(totalCost);
        record.setAiModelVersion("v1.0.0");
        record.setUserId(1L); // TODO: 从SecurityContext获取当前用户ID

        try {
            record.setRecommendedProducts(objectMapper.writeValueAsString(recommendedList));
        } catch (JsonProcessingException e) {
            record.setRecommendedProducts("[]");
        }

        return recommendationRepository.save(record);
    }

    /**
     * 估算产品成本（元/kg）
     * 根据养分含量简单估算
     */
    private double estimateProductCost(FertilizerProduct product) {
        double n = product.getNPct() != null ? product.getNPct().doubleValue() : 0;
        double p = product.getP2o5Pct() != null ? product.getP2o5Pct().doubleValue() : 0;
        double k = product.getK2oPct() != null ? product.getK2oPct().doubleValue() : 0;
        double totalNutrient = n + p + k;

        if (totalNutrient > 40) return 3.5;
        else if (totalNutrient > 25) return 2.8;
        else if (totalNutrient > 10) return 2.0;
        else return 1.5;
    }

    /**
     * 查询用户的推荐历史（分页）
     */
    public Page<FertilizerRecommendation> history(int page, int size, Long userId) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        return recommendationRepository.findByUserIdOrderByCreateTimeDesc(userId, pageRequest);
    }

    /**
     * 根据ID获取推荐详情
     */
    public FertilizerRecommendation getById(Long id) {
        return recommendationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("推荐记录不存在"));
    }
}
