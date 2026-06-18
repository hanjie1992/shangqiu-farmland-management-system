package com.sqnu.server.module.farmland.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 土壤采样记录数据传输对象
 */
@Data
@Schema(description = "土壤采样DTO")
public class SoilSampleDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联地块ID")
    private Long plotId;

    @Schema(description = "采样编号")
    private String sampleCode;

    @Schema(description = "采样日期")
    private LocalDate sampleDate;

    @Schema(description = "采样深度")
    private String sampleDepth;

    @Schema(description = "有机质含量（g/kg）")
    private BigDecimal organicMatter;

    @Schema(description = "全氮含量（g/kg）")
    private BigDecimal totalN;

    @Schema(description = "有效磷含量（mg/kg）")
    private BigDecimal availableP;

    @Schema(description = "速效钾含量（mg/kg）")
    private BigDecimal availableK;

    @Schema(description = "土壤酸碱度（pH）")
    private BigDecimal ph;

    @Schema(description = "含盐量（%）")
    private BigDecimal saltContent;

    @Schema(description = "容重（g/cm³）")
    private BigDecimal bulkDensity;

    @Schema(description = "微量元素含量（JSON）")
    private String traceElements;

    @Schema(description = "重金属含量（JSON）")
    private String heavyMetals;

    @Schema(description = "检测人员")
    private String tester;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
