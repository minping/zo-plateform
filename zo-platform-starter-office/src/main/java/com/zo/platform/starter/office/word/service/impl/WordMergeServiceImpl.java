package com.zo.platform.starter.office.word.service.impl;

import com.aspose.words.*;
import com.zo.platform.starter.office.word.converter.WordConvert;
import com.zo.platform.starter.office.word.service.WordMergeService;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhoump
 * @date 2026/12/8
 * @purpose
 */
@Service
public class WordMergeServiceImpl implements WordMergeService {

    private static License license = null;

    /**
     * 加载 license,若没有 license，则会出现水印。
     */
    static {
        InputStream is = null;
        try {
            String path =  "license.xml";
            is = WordConvert.class.getClassLoader().getResourceAsStream(path);
            license = new License();
            license.setLicense(is);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("加载aspose证书文件失败!");
        } finally {
            if (is != null) {
                try {
                    is.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    // ====================== LINQ 报表引擎版（推荐新模板使用） ======================

    /**
     * 万能邮件合并入口 - LINQ 引擎版（输出 DOCX）
     * 原生支持嵌套对象、数组循环、条件判断、图片插入
     *
     * @param templateBytes Word 模板字节数组（docx 格式）
     * @param data          数据体，支持嵌套 Map、List/数组、byte[] 图片
     * @return 合并完成后的 Word 文档字节数组
     */

    public byte[] mergeWordTemplate(byte[] templateBytes, Map<String, Object> data) throws Exception {
        return mergeWordTemplate(templateBytes, data, SaveFormat.DOCX);
    }

    /**
     * 邮件合并后直接导出 PDF - LINQ 引擎版
     */
    @Override
    public byte[] mergeWordTemplateToPdf(byte[] templateBytes, Map<String, Object> data) throws Exception {
        return mergeWordTemplate(templateBytes, data, SaveFormat.PDF);
    }

    /**
     * LINQ 引擎核心合并方法（内部通用）
     */

    public byte[] mergeWordTemplate(byte[] templateBytes, Map<String, Object> data, int saveFormat) throws Exception {
        // 参数校验
        if (templateBytes == null || templateBytes.length == 0) {
            throw new IllegalArgumentException("模板字节数组不能为空");
        }
        if (data == null) {
            throw new IllegalArgumentException("数据体不能为 null");
        }

        // 1. 加载模板文档
        try (ByteArrayInputStream bis = new ByteArrayInputStream(templateBytes)) {
            Document doc = new Document(bis);

            // 2. 初始化报表引擎
            ReportingEngine engine = new ReportingEngine();

            // 3. 引擎配置：允许缺失字段，避免字段不存在时直接报错
            // 如需严格校验字段完整性，可移除此配置
            engine.setOptions(ReportBuildOptions.ALLOW_MISSING_MEMBERS);

            // 可选：注册常用类型，支持模板中调用静态方法（如格式化、数学计算）
            // engine.registerKnownType(String.class);
            // engine.registerKnownType(Math.class);
            // engine.registerKnownType(java.time.LocalDateTime.class);

            // 4. 执行数据合并：Map 直接作为根数据源
            engine.buildReport(doc, data);

            // 5. 输出为字节数组
            try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                doc.save(bos, saveFormat);
                return bos.toByteArray();
            }
        }
    }

    // ====================== 传统 MERGEFIELD 版（兼容老模板） ======================

    /**
     * 传统邮件合并入口 - MERGEFIELD 版（输出 DOCX）
     * 兼容 Word 原生邮件合并模板，支持嵌套区域、点语法嵌套对象、byte[] 图片自动识别
     *
     * @param templateBytes Word 模板字节数组（docx 格式）
     * @param data          数据体，支持嵌套 Map、List/数组、byte[] 图片
     * @return 合并完成后的 Word 文档字节数组
     */
    public byte[] mergeWordByMailMerge(byte[] templateBytes, Map<String, Object> data) throws Exception {
        return mergeWordByMailMerge(templateBytes, data, SaveFormat.DOCX);
    }

    /**
     * 传统邮件合并后直接导出 PDF - MERGEFIELD 版
     */
    public byte[] mergeWordByMailMergeToPdf(byte[] templateBytes, Map<String, Object> data) throws Exception {
        return mergeWordByMailMerge(templateBytes, data, SaveFormat.PDF);
    }

    /**
     * 传统 MERGEFIELD 核心合并方法（内部通用）
     */
    private byte[] mergeWordByMailMerge(byte[] templateBytes, Map<String, Object> data, int saveFormat) throws Exception {
        if (templateBytes == null || templateBytes.length == 0) {
            throw new IllegalArgumentException("模板字节数组不能为空");
        }
        if (data == null) {
            throw new IllegalArgumentException("数据体不能为 null");
        }

        try (ByteArrayInputStream bis = new ByteArrayInputStream(templateBytes)) {
            Document doc = new Document(bis);
            MailMerge mailMerge = doc.getMailMerge();

            // 注册图片回调：字段值为 byte[] 时自动插入图片
            mailMerge.setFieldMergingCallback(new AutoImageMergeCallback());
            // 合并后删除未填充的空域，避免模板残留 «xxx» 标记
            mailMerge.setCleanupOptions(MailMergeCleanupOptions.REMOVE_UNUSED_FIELDS);

            // 1. 合并根级平级字段（支持点语法嵌套取值，如 user.name）
            mailMerge.execute(new MapMailMergeDataSource(data, "Root"));

            // 2. 遍历根数据中的集合，执行嵌套区域合并（TableStart/TableEnd）
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                List<Map<String, Object>> listData = convertToListMap(entry.getValue());
                if (listData != null) {
                    mailMerge.executeWithRegions(new MapMailMergeDataSource(listData, entry.getKey()));
                }
            }

            try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                doc.save(bos, saveFormat);
                return bos.toByteArray();
            }
        }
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
