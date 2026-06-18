package com.sqnu.server.module.fertilizer.service;

import com.sqnu.server.module.fertilizer.dto.FertilizerProductDTO;
import com.sqnu.server.module.fertilizer.dto.FertilizerQueryDTO;
import com.sqnu.server.module.fertilizer.entity.FertilizerIngredient;
import com.sqnu.server.module.fertilizer.entity.FertilizerProduct;
import com.sqnu.server.module.fertilizer.repository.FertilizerIngredientRepository;
import com.sqnu.server.module.fertilizer.repository.FertilizerProductRepository;
import jakarta.persistence.criteria.Predicate;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

/**
 * 肥料产品管理服务
 */
@Service
@RequiredArgsConstructor
public class FertilizerProductService {

    private final FertilizerProductRepository productRepository;
    private final FertilizerIngredientRepository ingredientRepository;

    /**
     * 分页查询产品列表（动态条件筛选）
     */
    public Page<FertilizerProduct> page(FertilizerQueryDTO query, int page, int size) {
        Specification<FertilizerProduct> spec = buildSpecification(query);
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        return productRepository.findAll(spec, pageRequest);
    }

    /**
     * 构建动态查询条件
     */
    private Specification<FertilizerProduct> buildSpecification(FertilizerQueryDTO query) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 逻辑删除过滤
            predicates.add(criteriaBuilder.equal(root.get("deleted"), 0));

            // 关键词模糊搜索（产品名称或企业名称）
            if (query.getKeyword() != null && !query.getKeyword().isBlank()) {
                String kw = "%" + query.getKeyword().trim() + "%";
                Predicate nameLike = criteriaBuilder.like(root.get("productName"), kw);
                Predicate companyLike = criteriaBuilder.like(root.get("companyName"), kw);
                predicates.add(criteriaBuilder.or(nameLike, companyLike));
            }

            // 企业名称精确匹配
            if (query.getCompanyName() != null && !query.getCompanyName().isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("companyName"), query.getCompanyName()));
            }

            // 产品形态筛选
            if (query.getProductForm() != null && !query.getProductForm().isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("productForm"), query.getProductForm()));
            }

            // 产品类别标签筛选
            if (query.getCategoryLabel() != null && !query.getCategoryLabel().isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("categoryLabel"), query.getCategoryLabel()));
            }

            // 聚类标签筛选
            if (query.getClusterLabel() != null) {
                predicates.add(criteriaBuilder.equal(root.get("clusterLabel"), query.getClusterLabel()));
            }

            // 省份筛选
            if (query.getProvince() != null && !query.getProvince().isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("province"), query.getProvince()));
            }

            // 最小总养分含量筛选
            if (query.getMinNutrient() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("totalInorganicPct"), query.getMinNutrient()));
            }

            // 最大总养分含量筛选
            if (query.getMaxNutrient() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("totalInorganicPct"), query.getMaxNutrient()));
            }

            // 发证日期范围筛选
            if (query.getStartDate() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("issueDate"), query.getStartDate()));
            }
            if (query.getEndDate() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("issueDate"), query.getEndDate()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * 根据ID获取产品详情
     */
    public FertilizerProduct getById(Long id) {
        return productRepository.findById(id)
                .filter(p -> p.getDeleted() == 0)
                .orElseThrow(() -> new RuntimeException("产品不存在"));
    }

    /**
     * 获取产品的原料成分列表
     */
    public List<FertilizerIngredient> getIngredients(Long productId) {
        return ingredientRepository.findByProductId(productId);
    }

    /**
     * 创建产品
     */
    @Transactional
    public void create(FertilizerProductDTO dto) {
        FertilizerProduct product = new FertilizerProduct();
        copyFromDTO(dto, product);
        productRepository.save(product);
    }

    /**
     * 更新产品
     */
    @Transactional
    public void update(Long id, FertilizerProductDTO dto) {
        FertilizerProduct product = getById(id);
        copyFromDTO(dto, product);
        productRepository.save(product);
    }

    /**
     * 逻辑删除产品
     */
    @Transactional
    public void delete(Long id) {
        FertilizerProduct product = getById(id);
        product.setDeleted(1);
        productRepository.save(product);
    }

    /**
     * 从DTO复制属性到实体
     */
    private void copyFromDTO(FertilizerProductDTO dto, FertilizerProduct product) {
        product.setSeqNo(dto.getSeqNo());
        product.setCompanyName(dto.getCompanyName());
        product.setProductName(dto.getProductName());
        product.setProductForm(dto.getProductForm());
        product.setNPct(dto.getNPct());
        product.setP2o5Pct(dto.getP2o5Pct());
        product.setK2oPct(dto.getK2oPct());
        product.setTotalInorganicPct(dto.getTotalInorganicPct());
        product.setOrganicMatterPct(dto.getOrganicMatterPct());
        product.setChlorineStatus(dto.getChlorineStatus());
        product.setRegNo(dto.getRegNo());
        product.setIssueDate(dto.getIssueDate());
        product.setValidUntil(dto.getValidUntil());
        product.setProvince(dto.getProvince());
        product.setCategoryLabel(dto.getCategoryLabel());
        product.setClusterLabel(dto.getClusterLabel());
        if (dto.getStatus() != null) {
            product.setStatus(dto.getStatus());
        }
    }

    /**
     * 从Excel文件导入产品数据
     */
    @Transactional
    public void importFromExcel(MultipartFile file) {
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();

            // 跳过表头行
            if (rowIterator.hasNext()) {
                rowIterator.next();
            }

            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                FertilizerProduct product = new FertilizerProduct();

                product.setSeqNo(getCellIntValue(row.getCell(0)));
                product.setCompanyName(getCellStringValue(row.getCell(1)));
                product.setProductName(getCellStringValue(row.getCell(2)));
                product.setProductForm(getCellStringValue(row.getCell(3)));
                product.setNPct(getCellBigDecimalValue(row.getCell(4)));
                product.setP2o5Pct(getCellBigDecimalValue(row.getCell(5)));
                product.setK2oPct(getCellBigDecimalValue(row.getCell(6)));
                product.setTotalInorganicPct(getCellBigDecimalValue(row.getCell(7)));
                product.setOrganicMatterPct(getCellBigDecimalValue(row.getCell(8)));
                product.setChlorineStatus(getCellStringValue(row.getCell(9)));
                product.setRegNo(getCellStringValue(row.getCell(10)));
                product.setIssueDate(getCellLocalDateValue(row.getCell(11)));
                product.setValidUntil(getCellLocalDateValue(row.getCell(12)));
                product.setProvince(getCellStringValue(row.getCell(13)));
                product.setCategoryLabel(getCellStringValue(row.getCell(14)));
                product.setClusterLabel(getCellIntValue(row.getCell(15)));

                if (product.getProductName() != null && !product.getProductName().isBlank()) {
                    productRepository.save(product);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Excel导入失败: " + e.getMessage(), e);
        }
    }

    /**
     * 导出产品数据到Excel
     */
    public void exportToExcel(HttpServletResponse response, FertilizerQueryDTO query) {
        Specification<FertilizerProduct> spec = buildSpecification(query);
        List<FertilizerProduct> products = productRepository.findAll(spec);

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("肥料产品列表");

            // 表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"序号", "企业名称", "产品名称", "产品形态", "N%", "P2O5%", "K2O%",
                    "总无机养分%", "有机质%", "氯离子状态", "登记证号", "发证日期", "有效期至", "省份", "类别标签"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(createHeaderStyle(workbook));
            }

            // 数据行
            int rowNum = 1;
            for (FertilizerProduct p : products) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(p.getSeqNo() != null ? p.getSeqNo() : 0);
                row.createCell(1).setCellValue(p.getCompanyName() != null ? p.getCompanyName() : "");
                row.createCell(2).setCellValue(p.getProductName() != null ? p.getProductName() : "");
                row.createCell(3).setCellValue(p.getProductForm() != null ? p.getProductForm() : "");
                row.createCell(4).setCellValue(p.getNPct() != null ? p.getNPct().doubleValue() : 0);
                row.createCell(5).setCellValue(p.getP2o5Pct() != null ? p.getP2o5Pct().doubleValue() : 0);
                row.createCell(6).setCellValue(p.getK2oPct() != null ? p.getK2oPct().doubleValue() : 0);
                row.createCell(7).setCellValue(p.getTotalInorganicPct() != null ? p.getTotalInorganicPct().doubleValue() : 0);
                row.createCell(8).setCellValue(p.getOrganicMatterPct() != null ? p.getOrganicMatterPct().doubleValue() : 0);
                row.createCell(9).setCellValue(p.getChlorineStatus() != null ? p.getChlorineStatus() : "");
                row.createCell(10).setCellValue(p.getRegNo() != null ? p.getRegNo() : "");
                row.createCell(11).setCellValue(p.getIssueDate() != null ? p.getIssueDate().toString() : "");
                row.createCell(12).setCellValue(p.getValidUntil() != null ? p.getValidUntil().toString() : "");
                row.createCell(13).setCellValue(p.getProvince() != null ? p.getProvince() : "");
                row.createCell(14).setCellValue(p.getCategoryLabel() != null ? p.getCategoryLabel() : "");
            }

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            String fileName = URLEncoder.encode("肥料产品数据.xlsx", StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName);

            workbook.write(response.getOutputStream());
            response.getOutputStream().flush();
        } catch (Exception e) {
            throw new RuntimeException("Excel导出失败: " + e.getMessage(), e);
        }
    }

    /**
     * 创建表头样式
     */
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    // ========== Excel工具方法 ==========

    private String getCellStringValue(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> null;
        };
    }

    private Integer getCellIntValue(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case NUMERIC -> (int) cell.getNumericCellValue();
            case STRING -> {
                try {
                    yield Integer.parseInt(cell.getStringCellValue().trim());
                } catch (NumberFormatException e) {
                    yield null;
                }
            }
            default -> null;
        };
    }

    private BigDecimal getCellBigDecimalValue(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case NUMERIC -> BigDecimal.valueOf(cell.getNumericCellValue());
            case STRING -> {
                try {
                    yield new BigDecimal(cell.getStringCellValue().trim());
                } catch (NumberFormatException e) {
                    yield null;
                }
            }
            default -> null;
        };
    }

    private LocalDate getCellLocalDateValue(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getDateCellValue().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                }
                yield null;
            }
            case STRING -> {
                try {
                    yield LocalDate.parse(cell.getStringCellValue().trim());
                } catch (Exception e) {
                    yield null;
                }
            }
            default -> null;
        };
    }
}
