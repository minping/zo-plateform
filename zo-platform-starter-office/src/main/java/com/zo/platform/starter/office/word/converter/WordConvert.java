package com.zo.platform.starter.office.word.converter;

import com.aspose.words.Document;
import com.aspose.words.ImageSaveOptions;
import com.aspose.words.License;
import com.aspose.words.SaveFormat;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * @author zhoump
 * @date 2026/11/26
 * @purpose
 */
public class WordConvert {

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

    /**
     * 用aspose把word转image
     *
     * @param certificateWordPath word文件路径
     * @param certificateImgPath  图片文件路径
     */
    public static void convertWordToImage(String certificateWordPath, String certificateImgPath) {
        try {
            Document doc = new Document(certificateWordPath);
            ImageSaveOptions iso = new ImageSaveOptions(SaveFormat.PNG);
            iso.setPrettyFormat(true);
            iso.setUseAntiAliasing(true);
            iso.setUseHighQualityRendering(true);
            doc.save(certificateImgPath, iso);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 用aspose把word转pdf
     * @param src
     * @param dest
     */
    public static void convertWordToPdf(File src, File dest) {
        try {
            Document srcDoc = null;
            try {
                srcDoc = new Document(src.getAbsolutePath());
                srcDoc.save(dest.getAbsolutePath(), SaveFormat.PDF);
            } finally {
                if (srcDoc != null) {
                    srcDoc.cleanup();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
