package com.sqnu.server.module.fertilizer.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.fertilizer.dto.CompanyProfileDTO;
import com.sqnu.server.module.fertilizer.entity.FertilizerCompany;
import com.sqnu.server.module.fertilizer.entity.FertilizerSimilarity;
import com.sqnu.server.module.fertilizer.service.FertilizerCompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 肥料企业管理控制器
 */
@RestController
@RequestMapping("/api/v1/fertilizer/company")
@RequiredArgsConstructor
public class FertilizerCompanyController {

    private final FertilizerCompanyService companyService;

    /**
     * 分页查询企业列表
     */
    @GetMapping("/page")
    public Result<Page<FertilizerCompany>> page(@RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "20") int size,
                                                 @RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) String province) {
        return Result.data(companyService.page(page, size, keyword, province));
    }

    /**
     * 获取企业画像详情（含产品列表和统计信息）
     */
    @GetMapping("/{id}")
    public Result<CompanyProfileDTO> getProfile(@PathVariable Long id) {
        return Result.data(companyService.getProfile(id));
    }

    /**
     * 获取与指定企业相似的其他企业列表
     */
    @GetMapping("/{id}/similar")
    public Result<List<FertilizerSimilarity>> getSimilar(@PathVariable Long id) {
        return Result.data(companyService.getSimilarCompanies(id));
    }
}
