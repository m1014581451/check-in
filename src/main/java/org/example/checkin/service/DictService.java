package org.example.checkin.service;

import org.example.checkin.model.entity.Dict;

import java.util.List;
import java.util.Map;

public interface DictService {
    /**
     * 初始化缓存：从数据库加载所有字典并写入 Redis
     */
    void initDictCache();

    /**
     * 获取某个类型的字典列表（先从 Redis，缺失则从 DB 加载并缓存）
     */
    List<Dict> getDictByType(String type);

    /**
     * 获取所有字典（Map\<type, List\<Dict\>\>）
     */
    Map<String, List<Dict>> getAllDicts();
}