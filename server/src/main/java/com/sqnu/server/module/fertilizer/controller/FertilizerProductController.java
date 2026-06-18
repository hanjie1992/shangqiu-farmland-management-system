package com.sqnu.server.module.fertilizer.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.fertilizer.dto.FertilizerProductDTO;
import com.sqnu.server.module.fertilizer.dto.FertilizerQueryDTO;
import com.sqnu.server.module.fertilizer.entity.FertilizerIngredient;
import com.sqnu.server.module.fertilizer.entity.FertilizerProduct;
import com.sqnu.server.module.fertilizer.service.FertilizerProductService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 肥料产品管理控制器
 */
@RestController
@RequestMapping("/api/v1/fertilizer/product")
@RequiredArgsConstructor
public class FertilizerProductController {

    private final FertilizerProductService productService;

    /**
     * 分页查询产品列表（支持动态筛选）
     */
    @GetMapping("/page")
    public Result<Page<FertilizerProduct>> page(FertilizerQueryDTO query,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        return Result.data(productService.page(query, page, size));
    }

    /**
     * 根据ID获取产品详情
     */
    @GetMapping("/{id}")
    public Result<FertilizerProduct> getById(@PathVariable Long id) {
        return Result.data(productService.getById(id));
    }

    /**
     * 创建产品
     */
    @PostMapping
    public Result<?> create(@Valid @RequestBody FertilizerProductDTO dto) {
        productService.create(dto);
        return Result.success("创建成功", null);
    }

    /**
     * 更新产品
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody FertilizerProductDTO dto) {
        productService.update(id, dto);
        return Result.success("更新成功", null);
    }

    /**
     * 删除产品（逻辑删除）
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.success("删除成功", null);
    }

    /**
     * 从Excel导入产品数据
     */
    @PostMapping("/import")
    public Result<?> importExcel(@RequestParam("file") MultipartFile file) {
        productService.importFromExcel(file);
        return Result.success("导入成功", null);
    }

    /**
     * 导出产品数据到Excel
     */
    @GetMapping("/export")
    public void exportExcel(HttpServletResponse response, FertilizerQueryDTO query) {
        productService.exportToExcel(response, query);
    }

    /**
     * 获取产品的原料成分列表
     */
    @GetMapping("/{id}/ingredients")
    public Result<List<FertilizerIngredient>> getIngredients(@PathVariable Long id) {
        return Result.data(productService.getIngredients(id));
    }
}
