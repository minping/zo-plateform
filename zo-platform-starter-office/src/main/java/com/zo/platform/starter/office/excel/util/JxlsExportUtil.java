package com.zo.platform.starter.office.excel.util;

import com.zo.platform.starter.exception.ZoException;
import com.zo.platform.starter.log.ZoLog;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.Map;

/**
 * excel模版填充+导出
 */
public class JxlsExportUtil {

    public static void export(HttpServletResponse response, InputStream is, String fileName, Map<String, Object> map) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        try {
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8") + ".xlsx");
            response.setCharacterEncoding("UTF-8");
            OutputStream os = response.getOutputStream();
            JxlsUtils.exportExcel(is, os, map);
            is.close();
            os.close();
        } catch (Exception e) {
            ZoLog.error("jxls导出异常",e);
        }
    }

    public static byte[] export(InputStream is,Map<String, Object> map) {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        try {
            JxlsUtils.exportExcel(is, os, map);
            return os.toByteArray();
        } catch (IOException e) {
            throw ZoException.create(20001,"jxls导出异常");
        } finally {
            try {
                os.close();
                is.close();
            } catch (IOException e) {
                ZoLog.error("关闭流异常",e);
            }
        }
    }

}
