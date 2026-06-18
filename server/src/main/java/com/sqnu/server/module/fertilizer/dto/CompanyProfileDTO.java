package com.sqnu.server.module.fertilizer.dto;

import com.sqnu.server.module.fertilizer.entity.FertilizerProduct;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

/**
 * 企业画像DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyProfileDTO {

    /** 企业名称 */
    private String companyName;

    /** 产品数量 */
    private Integer productCount;

    /** 平均氮含量 */
    private BigDecimal avgN;

    /** 平均磷含量 */
    private BigDecimal avgP;

    /** 平均钾含量 */
    private BigDecimal avgK;

    /** 主要产品类别 */
    private String mainCategories;

    /** 企业产品列表 */
    private List<FertilizerProduct> products;
}
