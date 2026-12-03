package com.zo.platform.starter.office.word.kit;

import cn.hutool.core.io.FileUtil;
import com.aspose.words.*;
import com.aspose.words.net.System.Data.DataRow;
import com.aspose.words.net.System.Data.DataTable;
import com.zo.platform.sdk.common.kit.StrKit;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.WritableRaster;
import java.beans.PropertyDescriptor;
import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.List;

public class WordContractKit {

    private static License license = null;

    /**
     * 加载 license
     * 由于 aspose是收费的，若没有 license，则会出现水印。
     */
    static {
        try {
            String path =  "license.xml";
            InputStream is = WordContractKit.class.getClassLoader().getResourceAsStream(path);
            license = new License();
            license.setLicense(is);
        } catch (Exception e) {
            throw new RuntimeException("自动加载aspose证书文件失败!");
        }
    }

    public static void executeMerge(RowCollection rows, int length, int cellIndex, boolean needCheckPre) {
        String tempText = null;
        int mergeCount = 1;
        for (int i = 1; i < length; i++) {
            Cell cell = rows.get(i).getCells().get(cellIndex);
            // 为空时是 
            if (cell != null && !"\u0007".equals(cell.getText())) {
                if (StrKit.equals(tempText, cell.getText())) {
                    if (needCheckPre) {
                        if (!StrKit.equals(rows.get(i).getCells().get(cellIndex - 1).getText(),
                                rows.get(i - 1).getCells().get(cellIndex - 1).getText())) {
                            continue;
                        }
                    }
                    if (mergeCount++ == 1) {
                        rows.get(i - 1).getCells().get(cellIndex).getCellFormat().setVerticalMerge(CellMerge.FIRST);
                    }
                    cell.getCellFormat().setVerticalMerge(CellMerge.PREVIOUS);
                } else {
                    tempText = cell.getText();
                    mergeCount = 1;
                }
            }
        }
    }

    public static void executeMergeByOtherCell(RowCollection rows, int length, int cellIndex,int byCellIndex) {
        String tempText = null;
        int mergeCount = 1;
        for (int i = 1; i < length; i++) {
            Cell cell = rows.get(i).getCells().get(cellIndex);
            Cell byCell = rows.get(i).getCells().get(byCellIndex);
            // 为空时是 
            if (cell != null  && byCell != null && !"\u0007".equals(byCell.getText())) {
                if (StrKit.equals(tempText, byCell.getText())) {
                    if (mergeCount++ == 1) {
                        rows.get(i - 1).getCells().get(cellIndex).getCellFormat().setVerticalMerge(CellMerge.FIRST);
                    }
                    cell.getCellFormat().setVerticalMerge(CellMerge.PREVIOUS);
                } else {
                    tempText = byCell.getText();
                    mergeCount = 1;
                }
            }
        }
    }

    /**
     * 根据其他列和自身列是否相同来进行合并
     * 只有当 byCellIndex 列的值相同 且 自身 cellIndex 列的值也相同时，才进行合并
     *
     * @param rows        行集合
     * @param length      要处理的行数
     * @param cellIndex   自身列索引（要判断合并的列）
     * @param byCellIndex 参考列索引（用来判断是否相同的参考列）
     */
    public static void executeMergeBySelfAndOtherCell(RowCollection rows, int length, int cellIndex, int byCellIndex) {
        String prevByValue = null;
        String prevSelfValue = null;
        boolean needMerge = false;
        for (int i = 0; i < length; i++) {
            Cell selfCell = rows.get(i).getCells().get(cellIndex);
            Cell byCell = rows.get(i).getCells().get(byCellIndex);
            String currByValue = getCellText(byCell);
            String currSelfValue = getCellText(selfCell);
            boolean byColumnMatch = StrKit.equals(prevByValue, currByValue);
            boolean selfColumnMatch = StrKit.equals(prevSelfValue, currSelfValue);
            if (byColumnMatch && selfColumnMatch) {
                if (!needMerge) {
                    rows.get(i - 1).getCells().get(cellIndex).getCellFormat().setVerticalMerge(CellMerge.FIRST);
                    needMerge = true;
                }
                if (selfCell != null) {
                    selfCell.getCellFormat().setVerticalMerge(CellMerge.PREVIOUS);
                }
            } else {
                needMerge = false;
            }
            prevByValue = currByValue;
            prevSelfValue = currSelfValue;
        }
    }

    /**
     * 根据其他列和自身列是否相同来进行合并
     * 只有当byCellIndexes 所有列的值相同 且 自身 cellIndex 列的值也相同时，才进行合并
     *
     * @param rows        行集合
     * @param length      要处理的行数
     * @param cellIndex   自身列索引（要判断合并的列）
     * @param byCellIndexes 参考列索引（用来判断是否相同的参考列）
     */
    public static void executeMergeByMultiRef(RowCollection rows, int length, int cellIndex, int... byCellIndexes) {
        // 存储上一行的所有参考列值
        String[] prevByValues = new String[byCellIndexes.length];
        // 上一行的自身列值
        String prevSelfValue = null;
        boolean needMerge = false;
        for (int i = 0; i < length; i++) {
            Cell selfCell = rows.get(i).getCells().get(cellIndex);
            String currSelfValue = getCellText(selfCell);
            // 获取当前行所有参考列的值
            String[] currByValues = new String[byCellIndexes.length];
            for (int j = 0; j < byCellIndexes.length; j++) {
                Cell byCell = rows.get(i).getCells().get(byCellIndexes[j]);
                currByValues[j] = getCellText(byCell);
            }
            // 判断：所有参考列是否都与上一行相同
            boolean allByColumnsMatch = true;
            for (int j = 0; j < byCellIndexes.length; j++) {
                if (!StrKit.equals(prevByValues[j], currByValues[j])) {
                    allByColumnsMatch = false;
                    break;
                }
            }
            // 判断自身列是否相同
            boolean selfColumnMatch = StrKit.equals(prevSelfValue, currSelfValue);
            if (allByColumnsMatch && selfColumnMatch) {
                // 所有条件都满足，需要合并
                if (!needMerge) {
                    rows.get(i - 1).getCells().get(cellIndex).getCellFormat().setVerticalMerge(CellMerge.FIRST);
                    needMerge = true;
                }
                if (selfCell != null) {
                    selfCell.getCellFormat().setVerticalMerge(CellMerge.PREVIOUS);
                }
            } else {
                needMerge = false;
            }
            // 更新上一行的值
            prevByValues = currByValues.clone();
            prevSelfValue = currSelfValue;
        }
    }

    private static String getCellText(Cell cell) {
        if (cell == null) {
            return null;
        }
        String text = cell.getText();
        if (text == null || "\u0007".equals(text)) {
            return null;
        }
        return text;
    }

    /**
     * 调整bufferedimage大小
     * @param source BufferedImage 原始image
     * @param targetW int  目标宽
     * @param targetH int  目标高
     * @param flag boolean 是否同比例调整
     * @return BufferedImage  返回新image
     */
    public static BufferedImage resizeBufferedImage(BufferedImage source, int targetW, int targetH, boolean flag) {
        int type = source.getType();
        BufferedImage target = null;
        double sx = (double) targetW / source.getWidth();
        double sy = (double) targetH / source.getHeight();
        if (flag && sx > sy) {
            sx = sy;
            targetW = (int) (sx * source.getWidth());
        } else if(flag && sx <= sy){
            sy = sx;
            targetH = (int) (sy * source.getHeight());
        }
        if (type == BufferedImage.TYPE_CUSTOM) { // handmade
            ColorModel cm = source.getColorModel();
            WritableRaster raster = cm.createCompatibleWritableRaster(targetW, targetH);
            boolean alphaPremultiplied = cm.isAlphaPremultiplied();
            target = new BufferedImage(cm, raster, alphaPremultiplied, null);
        } else {
            target = new BufferedImage(targetW, targetH, type);
        }
        Graphics2D g = target.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawRenderedImage(source, AffineTransform.getScaleInstance(sx, sy));
        g.dispose();
        return target;
    }


    public static Document appendDocument(Document mainDoc, Document addDoc, boolean isPortrait) {
        //设置书签，指定文档拼接的位置
        String bookmark = "point";
        DocumentBuilder builder = null;
        try {
            builder = new DocumentBuilder(mainDoc);
            BookmarkCollection bms = mainDoc.getRange().getBookmarks();
            Bookmark bm = bms.get(bookmark);
            if (bm != null) {
                builder.moveToBookmark(bookmark, true, false);
                builder.writeln();
                Node insertAfterNode = builder.getCurrentParagraph().getPreviousSibling();
                insertDocumentAfterNode(insertAfterNode, mainDoc, addDoc);
            }
            //设置纸张大小
            builder.getPageSetup().setPaperSize(PaperSize.A4);
            if (isPortrait) {
                //纵向纸张，
                builder.getPageSetup().setOrientation(Orientation.PORTRAIT);
                builder.insertBreak(BreakType.SECTION_BREAK_NEW_PAGE);
            } else {
                //横向
                builder.getPageSetup().setOrientation(Orientation.LANDSCAPE);
                builder.insertBreak(BreakType.SECTION_BREAK_NEW_PAGE);
            }
            //builder.insertBreak(BreakType.PAGE_BREAK);
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return mainDoc;
    }

    /**
     * 字节流合并文档(在文档末尾插入)
     * @param mainDoc
     * @param addDoc
     * @return
     * @throws Exception
     */
    public static byte[] concatDocByBytes(byte[] mainDoc, byte[] addDoc) throws Exception {
        // 合并文档
        Document mainDocument = new Document(new ByteArrayInputStream(mainDoc));
        Document addDocument = new Document(new ByteArrayInputStream(addDoc));
        mainDocument = insertDocumentAfterBookMark(mainDocument, addDocument, "");
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        mainDocument.save(outputStream, SaveFormat.DOC);
        return outputStream.toByteArray();
    }

    /**
     * 字节流合并文档(在指定位置插入)
     * @param mainDoc
     * @param addDoc
     * @return
     * @throws Exception
     */
    public static byte[] concatDocByBytesInner(byte[] mainDoc, byte[] addDoc,String bookmark) throws Exception {
        // 合并文档
        Document mainDocument = new Document(new ByteArrayInputStream(mainDoc));
        Document addDocument = new Document(new ByteArrayInputStream(addDoc));
        mainDocument = insertDocumentAfterBookMark(mainDocument, addDocument, bookmark);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        mainDocument.save(outputStream, SaveFormat.DOC);
        return outputStream.toByteArray();
    }

    /**
     * 字节流合并文档(另起新页)
     * @param mainDoc
     * @param addDoc
     * @return
     * @throws Exception
     */
    public static byte[] concatDocByBytesInsertBreak(byte[] mainDoc, byte[] addDoc,String bookmark) throws Exception {
        // 合并文档
        Document mainDocument = new Document(new ByteArrayInputStream(mainDoc));
        Document addDocument = new Document(new ByteArrayInputStream(addDoc));
        DocumentBuilder builder = new DocumentBuilder(addDocument);
        builder.insertBreak(BreakType.PAGE_BREAK);
        mainDocument = insertDocumentAfterBookMark(mainDocument, addDocument, bookmark);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        mainDocument.save(outputStream, SaveFormat.DOC);
        return outputStream.toByteArray();
    }

    /**
     * @Description 向书签后插入文档
     * @param mainDoc 主文档
     * @param tobeInserted 拼接的文档
     * @param bookmark 书签
     * @Return com.aspose.words.Document
     * @Author Mr.Walloce
     * @Date 2019/7/27 18:33
     */
    public static Document insertDocumentAfterBookMark(Document mainDoc, Document tobeInserted, String bookmark)
            throws Exception {
        if (mainDoc == null) {
            return null;
        } else if (tobeInserted == null) {
            return mainDoc;
        } else {
            //构建新文档
            DocumentBuilder mainDocBuilder = new DocumentBuilder(mainDoc);
            if (bookmark != null && bookmark.length() > 0) {
                //获取到书签
                BookmarkCollection bms = mainDoc.getRange().getBookmarks();
                Bookmark bm = bms.get(bookmark);
                if (bm != null) {
                    mainDocBuilder.moveToBookmark(bookmark, true, false);
                    mainDocBuilder.writeln();
                    //获取到插入的位置
                    Node insertAfterNode = mainDocBuilder.getCurrentParagraph().getPreviousSibling();
                    insertDocumentAfterNode(insertAfterNode, mainDoc, tobeInserted);
                }
            } else {
                appendDoc(mainDoc, tobeInserted, true);
            }

            return mainDoc;
        }
    }

    /**
     * @Description TODO
     * @param insertAfterNode 插入的位置
     * @param mainDoc
     * @param srcDoc
     * @Return void
     * @Author Mr.Walloce
     * @Date 2019/7/27 14:51
     */
    private static void insertDocumentAfterNode(Node insertAfterNode, Document mainDoc, Document srcDoc)
            throws Exception {
        if (insertAfterNode.getNodeType() != 8 & insertAfterNode.getNodeType() != 5) {
            throw new Exception("The destination node should be either a paragraph or table.");
        } else {
            CompositeNode dstStory = insertAfterNode.getParentNode();

            while (null != srcDoc.getLastSection().getBody().getLastParagraph()
                    && !srcDoc.getLastSection().getBody().getLastParagraph().hasChildNodes()) {
                srcDoc.getLastSection().getBody().getLastParagraph().remove();
            }

            NodeImporter importer = new NodeImporter(srcDoc, mainDoc, 1);
            int sectCount = srcDoc.getSections().getCount();

            for (int sectIndex = 0; sectIndex < sectCount; ++sectIndex) {
                Section srcSection = srcDoc.getSections().get(sectIndex);
                int nodeCount = srcSection.getBody().getChildNodes().getCount();

                for (int nodeIndex = 0; nodeIndex < nodeCount; ++nodeIndex) {
                    Node srcNode = srcSection.getBody().getChildNodes().get(nodeIndex);
                    Node newNode = importer.importNode(srcNode, true);
                    dstStory.insertAfter(newNode, insertAfterNode);
                    insertAfterNode = newNode;
                }
            }

        }
    }

    /**
     * @Description 文档拼接
     * @param dstDoc
     * @param srcDoc
     * @param includeSection
     * @Return void
     * @Author Mr.Walloce
     * @Date 2019/7/27 14:53
     */
    public static void appendDoc(Document dstDoc, Document srcDoc, boolean includeSection) throws Exception {
        if (includeSection) {
            Iterator<Section> var3 = srcDoc.getSections().iterator();
            while (var3.hasNext()) {
                Section srcSection = (Section) var3.next();
                Node dstNode = dstDoc.importNode(srcSection, true, 0);
                dstDoc.appendChild(dstNode);
            }
        } else {
            Node node = dstDoc.getLastSection().getBody().getLastParagraph();
            if (node == null) {
                node = new Paragraph(srcDoc);
                dstDoc.getLastSection().getBody().appendChild(node);
            }

            if (node.getNodeType() != 8 & node.getNodeType() != 5) {
                throw new Exception("Use appendDoc(dstDoc, srcDoc, true) instead of appendDoc(dstDoc, srcDoc, false)");
            }

            insertDocumentAfterNode(node, dstDoc, srcDoc);
        }
    }

    public static byte[] convert2ByteArray(InputStream inStream) throws IOException {
        ByteArrayOutputStream swapStream = new ByteArrayOutputStream();
        byte[] buff = new byte[1024];
        int rc = 0;
        while ((rc = inStream.read(buff, 0, 1024)) > 0) {
            swapStream.write(buff, 0, rc);
        }
        // in_b为转换之后的结果
        return swapStream.toByteArray();
    }
}
