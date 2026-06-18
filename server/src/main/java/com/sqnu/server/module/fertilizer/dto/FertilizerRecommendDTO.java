package com.sqnu.server.module.fertilizer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 肥料智能推荐请求DTO
 */
@Data
public class FertilizerRecommendDTO {

    /** 地块ID */
    @NotNull(message = "地块ID不能为空")
    private Long farmlandId;

    /** 作物类型 */
    @NotBlank(message = "作物类型不能为空")
    private String cropType;

    /** 目标产量（公斤/亩） */
    @NotNull(message = "目标产量不能为空")
    private BigDecimal targetYield;

    /** 土壤氮含量 */
    @NotNull(message = "土壤氮含量不能为空")
    private BigDecimal soilN;

    /** 土壤磷含量 */
    @NotNull(message = "土壤磷含量不能为空")
    private BigDecimal soilP;

    /** 土壤钾含量 */
    @NotNull(message = "土壤钾含量不能为空")
    private BigDecimal soilK;

    /** 土壤有机质含量 */
    @NotNull(message = "土壤有机质含量不能为空")
    private BigDecimal soilOrganic;
}
