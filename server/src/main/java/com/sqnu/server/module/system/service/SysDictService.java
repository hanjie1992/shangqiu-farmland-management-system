package com.sqnu.server.module.system.service;

import com.sqnu.server.common.exception.BusinessException;
import com.sqnu.server.module.system.entity.SysDict;
import com.sqnu.server.module.system.repository.SysDictRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 系统字典业务层
 */
@Service
@RequiredArgsConstructor
public class SysDictService {

    private final SysDictRepository sysDictRepository;

    /**
     * 根据字典类型获取字典项列表
     */
    public List<SysDict> getByType(String dictType) {
        return sysDictRepository.findByDictType(dictType);
    }

    /**
     * 获取字典树结构
     */
    public List<SysDict> treeList() {
        List<SysDict> allDicts = sysDictRepository.findAll();
        return buildTree(allDicts, 0L);
    }

    /**
     * 递归构建字典树
     */
    private List<SysDict> buildTree(List<SysDict> allDicts, Long parentId) {
        List<SysDict> tree = new ArrayList<>();
        for (SysDict dict : allDicts) {
            if (dict.getParentId().equals(parentId)) {
                List<SysDict> children = buildTree(allDicts, dict.getId());
                dict.setChildren(children);
                tree.add(dict);
            }
        }
        tree.sort(Comparator.comparing(SysDict::getSortOrder, Comparator.nullsLast(Comparator.naturalOrder())));
        return tree;
    }
}
