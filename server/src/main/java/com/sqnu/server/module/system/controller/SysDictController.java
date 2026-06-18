package com.sqnu.server.module.system.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.system.entity.SysDict;
import com.sqnu.server.module.system.service.SysDictService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统字典控制器
 */
@RestController
@RequestMapping("/api/v1/system/dict")
@RequiredArgsConstructor
public class SysDictController {

    private final SysDictService sysDictService;

    /**
     * 根据字典类型获取字典项列表
     */
    @GetMapping("/type/{dictType}")
    public Result<List<SysDict>> getByType(@PathVariable String dictType) {
        List<SysDict> list = sysDictService.getByType(dictType);
        return Result.data(list);
    }

    /**
     * 获取字典树
     */
    @GetMapping("/tree")
    public Result<List<SysDict>> treeList() {
        List<SysDict> tree = sysDictService.treeList();
        return Result.data(tree);
    }
}
