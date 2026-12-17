package com.zo.platform.starter.office.word.service.impl;

import com.aspose.words.IMailMergeDataSource;
import com.aspose.words.ref.Ref;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhoump
 * @date 2026/12/8
 * @purpose
 */
public class MapMailMergeDataSource implements IMailMergeDataSource {
    private final List<Map<String, Object>> dataList;
    private int cursor = -1;
    private final String tableName;

    /**
     * 单条数据构造器
     * 替换 JDK9+ List.of 为 JDK8 原生 Collections.singletonList
     */
    public MapMailMergeDataSource(Map<String, Object> data, String tableName) {
        this.dataList = Collections.singletonList(data);
        this.tableName = tableName;
    }

    public MapMailMergeDataSource(List<Map<String, Object>> dataList, String tableName) {
        this.dataList = dataList;
        this.tableName = tableName;
    }

    /**
     * 官方标准签名：通过 Ref<Object> 输出字段值
     * @param fieldName 字段名（支持点语法嵌套）
     * @param ref 输出参数引用，用于回传字段值
     * @return true 表示字段已处理
     */
    @Override
    public boolean getValue(String fieldName, Ref<Object> ref) {
        Map<String, Object> current = dataList.get(cursor);
        ref.set(getNestedValue(current, fieldName));
        return true;
    }

    @Override
    public boolean moveNext() {
        cursor++;
        return cursor < dataList.size();
    }


    @Override
    public IMailMergeDataSource getChildDataSource(String tableName) {
        Map<String, Object> current = dataList.get(cursor);
        Object childData = current.get(tableName);
        List<Map<String, Object>> childList = convertToListMap(childData);
        return childList != null ? new MapMailMergeDataSource(childList, tableName) : null;
    }

    @Override
    public String getTableName() {
        return tableName;
    }

    /**
     * 递归解析点语法，获取嵌套 Map 中的值
     */
    private Object getNestedValue(Map<String, Object> map, String fieldPath) {
        String[] keys = fieldPath.split("\\.", 2);
        String firstKey = keys[0];
        if (!map.containsKey(firstKey)) {
            return null;
        }
        Object val = map.get(firstKey);
        if (keys.length == 1) {
            return val;
        }
        if (val instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> nestedMap = (Map<String, Object>) val;
            return getNestedValue(nestedMap, keys[1]);
        }
        return null;
    }

    /**
     * 将 Object 转换为 List<Map<String, Object>>，适配 List 和数组类型
     * 增加 SuppressWarnings 消除泛型强转警告（有 instanceof 校验保证运行时安全）
     */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> convertToListMap(Object value) {
        if (value instanceof List) {
            List<?> list = (List<?>) value;
            if (!list.isEmpty() && list.get(0) instanceof Map) {
                return (List<Map<String, Object>>) list;
            }
        } else if (value != null && value.getClass().isArray()) {
            Object[] arr = (Object[]) value;
            if (arr.length > 0 && arr[0] instanceof Map) {
                return Arrays.stream(arr)
                        .map(o -> (Map<String, Object>) o)
                        .collect(Collectors.toList());
            }
        }
        return null;
    }
}
