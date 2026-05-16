package org.example.checkin.common.util;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.checkin.model.entity.Dict;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 字典工具类：无需注入，直接静态调用
 * 支持通过 type+value 获取 label，或 type+label 获取 value
 */
@Component
public class DictUtil implements ApplicationContextAware {
    // 静态缓存：key=type，value=Map<value, label>
    private static final Map<String, Map<String, String>> DICT_VALUE_LABEL_MAP = new ConcurrentHashMap<>();
    // 静态缓存：key=type，value=Map<label, value>
    private static final Map<String, Map<String, String>> DICT_LABEL_VALUE_MAP = new ConcurrentHashMap<>();

    // Spring 上下文（用于获取Bean）
    private static ApplicationContext applicationContext;
    // 复用Redis和ObjectMapper（与DictServiceImpl保持一致）
    private static StringRedisTemplate stringRedisTemplate;
    private static ObjectMapper objectMapper;

    // Redis字典缓存Key（与DictServiceImpl一致）
    private static final String REDIS_DICT_KEY = "dict:map";

    /**
     * 初始化字典缓存（静态初始化，只执行一次）
     */
    private static void initDictCache() {
        if (!DICT_VALUE_LABEL_MAP.isEmpty()) {
            return; // 已初始化，直接返回
        }

        // 从Spring上下文获取依赖Bean
        if (stringRedisTemplate == null) {
            stringRedisTemplate = applicationContext.getBean(StringRedisTemplate.class);
        }
        if (objectMapper == null) {
            objectMapper = applicationContext.getBean(ObjectMapper.class);
        }

        // 1. 优先从Redis加载字典
        Map<Object, Object> redisDictEntries = stringRedisTemplate.opsForHash().entries(REDIS_DICT_KEY);
        if (redisDictEntries != null && !redisDictEntries.isEmpty()) {
            loadDictFromRedis(redisDictEntries);
            return;
        }

        // 2. Redis无数据，从DictService加载（兜底）
        try {
            org.example.checkin.service.DictService dictService = applicationContext.getBean(org.example.checkin.service.DictService.class);
            Map<String, List<Dict>> allDicts = dictService.getAllDicts();
            loadDictFromList(allDicts);
        } catch (Exception e) {
            throw new RuntimeException("初始化字典缓存失败", e);
        }
    }

    /**
     * 从Redis数据加载到静态缓存
     */
    private static void loadDictFromRedis(Map<Object, Object> redisEntries) {
        redisEntries.forEach((typeObj, jsonObj) -> {
            String type = typeObj.toString();
            String json = jsonObj.toString();
            try {
                List<Dict> dictList = objectMapper.readValue(json, new TypeReference<List<Dict>>() {});
                if (dictList == null || dictList.isEmpty()) {
                    return;
                }
                // 构建 value->label 和 label->value 映射
                Map<String, String> valueLabelMap = dictList.stream()
                        .collect(Collectors.toMap(
                                Dict::getValue,
                                Dict::getLabel,
                                (v1, v2) -> v1 // 重复value取第一个
                        ));
                Map<String, String> labelValueMap = dictList.stream()
                        .collect(Collectors.toMap(
                                Dict::getLabel,
                                Dict::getValue,
                                (v1, v2) -> v1 // 重复label取第一个
                        ));
                // 放入静态缓存
                DICT_VALUE_LABEL_MAP.put(type, valueLabelMap);
                DICT_LABEL_VALUE_MAP.put(type, labelValueMap);
            } catch (Exception e) {
                throw new RuntimeException("解析Redis字典数据失败，type=" + type, e);
            }
        });
    }

    /**
     * 从DictService返回的List加载到静态缓存
     */
    private static void loadDictFromList(Map<String, List<Dict>> allDicts) {
        allDicts.forEach((type, dictList) -> {
            if (dictList == null || dictList.isEmpty()) {
                return;
            }
            // 构建 value->label 和 label->value 映射
            Map<String, String> valueLabelMap = dictList.stream()
                    .collect(Collectors.toMap(
                            Dict::getValue,
                            Dict::getLabel,
                            (v1, v2) -> v1
                    ));
            Map<String, String> labelValueMap = dictList.stream()
                    .collect(Collectors.toMap(
                            Dict::getLabel,
                            Dict::getValue,
                            (v1, v2) -> v1
                    ));
            // 放入静态缓存
            DICT_VALUE_LABEL_MAP.put(type, valueLabelMap);
            DICT_LABEL_VALUE_MAP.put(type, labelValueMap);
        });
    }

    /**
     * 核心方法：通过 type + value 获取 label
     * @param type 字典类型（如user_status、gender）
     * @param value 字典值（如1、2）
     * @return 字典标签，未找到返回空字符串
     */
    public static String getLabelByTypeAndValue(String type, String value) {
        // 空值校验
        if (type == null || value == null) {
            return "";
        }
        // 初始化缓存
        initDictCache();
        // 获取映射
        Map<String, String> valueLabelMap = DICT_VALUE_LABEL_MAP.get(type);
        if (valueLabelMap == null) {
            return "";
        }
        return valueLabelMap.getOrDefault(value, "");
    }

    /**
     * 重载方法：value为Integer类型（适配枚举的code）
     */
    public static String getLabelByTypeAndValue(String type, Integer value) {
        if (value == null) {
            return "";
        }
        return getLabelByTypeAndValue(type, value.toString());
    }

    /**
     * 核心方法：通过 type + label 获取 value
     * @param type 字典类型（如user_status、gender）
     * @param label 字典标签（如正常、男）
     * @return 字典值，未找到返回空字符串
     */
    public static String getValueByTypeAndLabel(String type, String label) {
        // 空值校验
        if (type == null || label == null) {
            return "";
        }
        // 初始化缓存
        initDictCache();
        // 获取映射
        Map<String, String> labelValueMap = DICT_LABEL_VALUE_MAP.get(type);
        if (labelValueMap == null) {
            return "";
        }
        return labelValueMap.getOrDefault(label, "");
    }

    /**
     * 清空缓存（用于字典更新后刷新）
     */
    public static void clearCache() {
        DICT_VALUE_LABEL_MAP.clear();
        DICT_LABEL_VALUE_MAP.clear();
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        DictUtil.applicationContext = applicationContext;
    }
}