package com.sqnu.server.module.fertilizer.service;

import com.sqnu.server.module.fertilizer.dto.CompanyProfileDTO;
import com.sqnu.server.module.fertilizer.entity.FertilizerCompany;
import com.sqnu.server.module.fertilizer.entity.FertilizerProduct;
import com.sqnu.server.module.fertilizer.entity.FertilizerSimilarity;
import com.sqnu.server.module.fertilizer.repository.FertilizerCompanyRepository;
import com.sqnu.server.module.fertilizer.repository.FertilizerProductRepository;
import com.sqnu.server.module.fertilizer.repository.FertilizerSimilarityRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 肥料企业管理服务
 */
@Service
@RequiredArgsConstructor
public class FertilizerCompanyService {

    private final FertilizerCompanyRepository companyRepository;
    private final FertilizerProductRepository productRepository;
    private final FertilizerSimilarityRepository similarityRepository;

    /**
     * 分页查询企业列表
     */
    public Page<FertilizerCompany> page(int page, int size, String keyword, String province) {
        Specification<FertilizerCompany> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("deleted"), 0));

            if (keyword != null && !keyword.isBlank()) {
                String kw = "%" + keyword.trim() + "%";
                predicates.add(cb.like(root.get("name"), kw));
            }
            if (province != null && !province.isBlank()) {
                predicates.add(cb.equal(root.get("province"), province));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "productCount"));
        return companyRepository.findAll(spec, pageRequest);
    }

    /**
     * 获取企业画像详情（含产品列表和统计信息）
     */
    public CompanyProfileDTO getProfile(Long companyId) {
        FertilizerCompany company = companyRepository.findById(companyId)
                .filter(c -> c.getDeleted() == 0)
                .orElseThrow(() -> new RuntimeException("企业不存在"));

        List<FertilizerProduct> products = productRepository.findByCompanyName(company.getName());

        // 计算企业的平均N、P、K
        BigDecimal avgN = calcAvg(products.stream().map(FertilizerProduct::getNPct).filter(Objects::nonNull).toList());
        BigDecimal avgP = calcAvg(products.stream().map(FertilizerProduct::getP2o5Pct).filter(Objects::nonNull).toList());
        BigDecimal avgK = calcAvg(products.stream().map(FertilizerProduct::getK2oPct).filter(Objects::nonNull).toList());

        // 统计主要产品类别
        String mainCategories = products.stream()
                .map(FertilizerProduct::getCategoryLabel)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.joining(","));

        CompanyProfileDTO dto = new CompanyProfileDTO();
        dto.setCompanyName(company.getName());
        dto.setProductCount(products.size());
        dto.setAvgN(avgN);
        dto.setAvgP(avgP);
        dto.setAvgK(avgK);
        dto.setMainCategories(mainCategories.isEmpty() ? company.getMainCategories() : mainCategories);
        dto.setProducts(products);

        return dto;
    }

    /**
     * 获取与指定企业相似的其他企业（基于Jaccard相似系数）
     */
    public List<FertilizerSimilarity> getSimilarCompanies(Long companyId) {
        return similarityRepository.findByCompanyAIdOrCompanyBIdOrderByJaccardCoefficientDesc(companyId);
    }

    /**
     * 重新计算所有企业之间的相似度矩阵
     * 基于企业产品类别集合的Jaccard相似系数
     */
    @Transactional
    public void recalculateSimilarity() {
        List<FertilizerCompany> companies = companyRepository.findByDeleted(0);

        // 清理旧数据
        similarityRepository.deleteAll();

        // 构建企业->产品类别集合的映射
        Map<Long, Set<String>> companyCategories = new LinkedHashMap<>();
        for (FertilizerCompany company : companies) {
            List<FertilizerProduct> products = productRepository.findByCompanyName(company.getName());
            Set<String> categories = products.stream()
                    .map(FertilizerProduct::getCategoryLabel)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            companyCategories.put(company.getId(), categories);
        }

        // 计算两两之间的Jaccard系数
        List<FertilizerSimilarity> similarities = new ArrayList<>();
        List<FertilizerCompany> companyList = companies.stream().toList();

        for (int i = 0; i < companyList.size(); i++) {
            for (int j = i + 1; j < companyList.size(); j++) {
                FertilizerCompany a = companyList.get(i);
                FertilizerCompany b = companyList.get(j);

                Set<String> setA = companyCategories.getOrDefault(a.getId(), Set.of());
                Set<String> setB = companyCategories.getOrDefault(b.getId(), Set.of());

                // 计算Jaccard系数: |A ∩ B| / |A ∪ B|
                Set<String> intersection = new HashSet<>(setA);
                intersection.retainAll(setB);

                Set<String> union = new HashSet<>(setA);
                union.addAll(setB);

                BigDecimal jaccard;
                if (union.isEmpty()) {
                    jaccard = BigDecimal.ZERO;
                } else {
                    jaccard = BigDecimal.valueOf(intersection.size())
                            .divide(BigDecimal.valueOf(union.size()), 4, RoundingMode.HALF_UP);
                }

                FertilizerSimilarity sim = new FertilizerSimilarity();
                sim.setCompanyAId(a.getId());
                sim.setCompanyBId(b.getId());
                sim.setCompanyAName(a.getName());
                sim.setCompanyBName(b.getName());
                sim.setJaccardCoefficient(jaccard);
                similarities.add(sim);
            }
        }

        similarityRepository.saveAll(similarities);

        // 更新企业的相似产品数量等信息
        for (FertilizerCompany company : companies) {
            List<FertilizerProduct> products = productRepository.findByCompanyName(company.getName());
            company.setProductCount(products.size());
            company.setAvgNPct(calcAvg(products.stream().map(FertilizerProduct::getNPct).filter(Objects::nonNull).toList()));
            company.setAvgPPct(calcAvg(products.stream().map(FertilizerProduct::getP2o5Pct).filter(Objects::nonNull).toList()));
            company.setAvgKPct(calcAvg(products.stream().map(FertilizerProduct::getK2oPct).filter(Objects::nonNull).toList()));
            company.setMainCategories(products.stream()
                    .map(FertilizerProduct::getCategoryLabel)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.joining(",")));
            companyRepository.save(company);
        }
    }

    /**
     * 计算平均值
     */
    private BigDecimal calcAvg(List<BigDecimal> list) {
        if (list == null || list.isEmpty()) return BigDecimal.ZERO;
        BigDecimal sum = list.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(list.size()), 3, RoundingMode.HALF_UP);
    }
}
