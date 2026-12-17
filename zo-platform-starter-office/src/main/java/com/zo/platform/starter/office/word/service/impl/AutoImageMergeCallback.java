package com.zo.platform.starter.office.word.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.aspose.words.*;

import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.Optional;

/**
 * @author zhoump
 * @date 2026/12/8
 * @purpose
 */
public class AutoImageMergeCallback implements IFieldMergingCallback {
    private final Double width;
    private final Double height;

    public AutoImageMergeCallback() {
        this(null, null);
    }

    public AutoImageMergeCallback(Double width, Double height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public void fieldMerging(FieldMergingArgs args) throws Exception {
        Object value = args.getFieldValue();
        if (value instanceof byte[]) {
            DocumentBuilder builder = new DocumentBuilder(args.getDocument());
            builder.moveToMergeField(args.getFieldName(), true, false);
            if (width != null && height != null) {
                builder.insertImage((byte[]) value, width, height);
            } else {
                builder.insertImage((byte[]) value);
            }
            args.setText("");
        }
    }

    @Override
    public void imageFieldMerging(ImageFieldMergingArgs e) {
        // 预留：处理 INCLUDEPICTURE 类型合并域
        if (ObjectUtil.isNotEmpty(e.getFieldValue()) && !"null".equals(e.getFieldValue())) {
            ByteArrayInputStream imageStream = new ByteArrayInputStream(Base64.getDecoder().decode(e.getFieldValue().toString()));
            e.setImageStream(imageStream);
            e.setImageWidth(new MergeFieldImageDimension(width, MergeFieldImageDimensionUnit.POINT));
            e.setImageHeight(new MergeFieldImageDimension(height, MergeFieldImageDimensionUnit.POINT));
        }
    }
}
