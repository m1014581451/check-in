package org.example.checkin.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.checkin.mapper.DictMapper;
import org.example.checkin.model.entity.Dict;
import org.example.checkin.service.DictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 字典服务实现：DB <-> Redis 缓存
 */
@Service
public class DictServiceImpl extends ServiceImpl<DictMapper, Dict> implements DictService {

    private static final String REDIS_DICT_KEY = "dict:map";

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void initDictCache() {
        // 从 DB 查询所有未被软删除的字典
        LambdaQueryWrapper<Dict> wrapper = new LambdaQueryWrapper<Dict>()
                .isNull(Dict::getDeletedAt);
        List<Dict> all = baseMapper.selectList(wrapper);
        if (all == null) {
            return;
        }
        // 按 type 分组
        Map<String, List<Dict>> grouped = all.stream()
                .collect(Collectors.groupingBy(Dict::getType));
        // 写入 Redis Hash：field = type, value = json(list)
        grouped.forEach((type, list) -> {
            try {
                String json = objectMapper.writeValueAsString(list);
                stringRedisTemplate.opsForHash().put(REDIS_DICT_KEY, type, json);
            } catch (Exception e) {
                // 记录或忽略，根据项目日志策略，这里简单打印
                e.printStackTrace();
            }
        });
    }

    @Override
    public List<Dict> getDictByType(String type) {
        if (type == null) {
            return Collections.emptyList();
        }
        Object raw = stringRedisTemplate.opsForHash().get(REDIS_DICT_KEY, type);
        if (raw != null) {
            try {
                String json = raw.toString();
                List<Dict> list = objectMapper.readValue(json, new TypeReference<List<Dict>>() {});
                return list == null ? Collections.emptyList() : list;
            } catch (Exception e) {
                e.printStackTrace();
                // 发生反序列化错误时回退到 DB
            }
        }
        // 缓存未命中或反序列化失败，回退到 DB 并缓存
        LambdaQueryWrapper<Dict> wrapper = new LambdaQueryWrapper<Dict>()
                .eq(Dict::getType, type)
                .isNull(Dict::getDeletedAt);
        List<Dict> list = baseMapper.selectList(wrapper);
        try {
            String json = objectMapper.writeValueAsString(list);
            stringRedisTemplate.opsForHash().put(REDIS_DICT_KEY, type, json);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list == null ? Collections.emptyList() : list;
    }

    @Override
    public Map<String, List<Dict>> getAllDicts() {
        Map<Object, Object> entries = stringRedisTemplate.opsForHash().entries(REDIS_DICT_KEY);
        if (entries != null && !entries.isEmpty()) {
            Map<String, List<Dict>> result = new HashMap<>();
            entries.forEach((k, v) -> {
                try {
                    String json = v.toString();
                    List<Dict> list = objectMapper.readValue(json, new TypeReference<List<Dict>>() {});
                    result.put(k.toString(), list == null ? Collections.emptyList() : list);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            return result;
        }
        // 缓存空或未命中：从 DB 加载全部并缓存
        LambdaQueryWrapper<Dict> wrapper = new LambdaQueryWrapper<Dict>().isNull(Dict::getDeletedAt);
        List<Dict> all = baseMapper.selectList(wrapper);
        Map<String, List<Dict>> grouped = all.stream().collect(Collectors.groupingBy(Dict::getType));
        grouped.forEach((type, list) -> {
            try {
                String json = objectMapper.writeValueAsString(list);
                stringRedisTemplate.opsForHash().put(REDIS_DICT_KEY, type, json);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        return grouped;
    }
}
