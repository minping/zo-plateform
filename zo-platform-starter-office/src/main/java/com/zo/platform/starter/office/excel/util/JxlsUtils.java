package com.zo.platform.starter.office.excel.util;

import com.zo.platform.starter.log.ZoLog;
import org.jxls.common.Context;
import org.jxls.transform.Transformer;
import org.jxls.util.JxlsHelper;

import java.io.*;
import java.nio.file.Files;
import java.util.Map;

/**
 * excel模版填充
 */
public class JxlsUtils {

    /**
     * Jxls导出工具
     * <p>【契约】is、os 由调用方使用 try-with-resources 关闭，本方法不关闭流</p>
     * @param is 模板输入流（classpath/文件流）
     * @param os 输出流（HttpServletResponse.getOutputStream / FileOutputStream）
     * @param model 模板数据
     * @throws IOException 渲染异常
     */
    public static void exportExcel(InputStream is, OutputStream os, Map<String, Object> model) throws IOException {
        long start = System.currentTimeMillis();
        Context context = new Context();
        if (model != null && !model.isEmpty()) {
            for (Map.Entry<String, Object> entry : model.entrySet()) {
                context.putVar(entry.getKey(), entry.getValue());
            }
        }
        // 无状态工具复用单例；非线程安全就改成 new JxlsTools()
        context.putVar("tools", new JxlsTools());

        JxlsHelper jxlsHelper = JxlsHelper.getInstance();
        Transformer transformer = jxlsHelper.createTransformer(is, os);
        jxlsHelper.processTemplate(context, transformer);

        long cost = System.currentTimeMillis() - start;
        ZoLog.info("[jxls导出完成] 耗时:{}ms", cost);
    }

    public static void exportExcel(File xls, File out, Map<String, Object> model) throws FileNotFoundException, IOException {
        exportExcel(Files.newInputStream(xls.toPath()), Files.newOutputStream(out.toPath()), model);
    }

    public static void exportExcel(String templatePath, OutputStream os, Map<String, Object> model) throws Exception {
        File template = getTemplate(templatePath);
        if(template != null){
            exportExcel(Files.newInputStream(template.toPath()), os, model);
        } else {
            throw new Exception("Excel 模板未找到。");
        }
    }

    //获取jxls模版文件
    public static File getTemplate(String path){
        File template = new File(path);
        if(template.exists()){
            return template;
        }
        return null;
    }
}
