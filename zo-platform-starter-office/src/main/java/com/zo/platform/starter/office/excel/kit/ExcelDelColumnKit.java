package com.zo.platform.starter.office.excel.kit;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author zhoump
 * @date 2026/12/2
 * @purpose
 */
public class ExcelDelColumnKit {

    /**
     * 按表头白名单保留列，其余列删除
     *
     * @param sheet             工作表
     * @param keepHeaders       需要保留的表头集合（大小写无关，自动 trim）
     * @param headerRowIndex    表头所在行下标，从 0 开始
     * @param deleteBlankHeader true=表头为空的列也删除；false=空表头列保留
     * @return 在模板中找不到的表头（便于提示用户核对列名）
     */
    public static void filterColumnsByHeader(Sheet sheet,
                                                     List<String> keepHeaders,
                                                     int headerRowIndex,
                                                     boolean deleteBlankHeader) {
        Set<String> keepSet = new HashSet<String>();
        for (String h : keepHeaders) {
            if (h != null) {
                keepSet.add(normalize(h));
            }
        }

        int maxCol = findMaxUsedColumnIndex(sheet);
        // 关键：从右往左删，避免列下标位移
        for (int c = maxCol; c >= 0; c--) {
            String header = getHeaderText(sheet, headerRowIndex, c);
            boolean blank = (header == null || header.trim().isEmpty());
            if (blank) {
                if (deleteBlankHeader) {
                    deleteColumn(sheet, c);
                }
                continue;
            }
            if (!keepSet.contains(normalize(header))) {
                deleteColumn(sheet, c);
            }
        }
    }

    /**
     * 删除指定列，右侧单元格整体左移一列
     */
    public static void deleteColumn(Sheet sheet, int delColIndex) {
        if (delColIndex < 0) {
            throw new IllegalArgumentException("列下标不能小于 0");
        }
        int maxCol = findMaxUsedColumnIndex(sheet);
        if (delColIndex > maxCol) {
            return;
        }

        // 1. 先处理合并单元格
        shiftMergedRegions(sheet, delColIndex);

        // 2. 逐行左移单元格
        int lastRowNum = sheet.getLastRowNum();
        for (int r = 0; r <= lastRowNum; r++) {
            Row row = sheet.getRow(r);
            if (row == null) {
                continue;
            }
            int lastCellNum = row.getLastCellNum();
            if (lastCellNum <= delColIndex) {
                continue;
            }
            for (int c = delColIndex; c < lastCellNum - 1; c++) {
                Cell srcCell = row.getCell(c + 1);
                Cell targetCell = row.getCell(c);
                if (srcCell != null) {
                    if (targetCell == null) {
                        targetCell = row.createCell(c);
                    }
                    copyCell(srcCell, targetCell);
                } else {
                    if (targetCell != null) {
                        row.removeCell(targetCell);
                    }
                }
            }
            // 清掉末尾残留
            Cell lastCell = row.getCell(lastCellNum - 1);
            if (lastCell != null) {
                row.removeCell(lastCell);
            }
        }

        // 3. 列宽同步左移
        for (int c = delColIndex; c < maxCol; c++) {
            sheet.setColumnWidth(c, sheet.getColumnWidth(c + 1));
        }
        sheet.setColumnWidth(maxCol, 256 * 8);

        // 4. 隐藏状态同步左移（重要：模板常有隐藏列）
        boolean lastHidden = sheet.isColumnHidden(maxCol);
        for (int c = delColIndex; c < maxCol; c++) {
            sheet.setColumnHidden(c, sheet.isColumnHidden(c + 1));
        }
        sheet.setColumnHidden(maxCol, lastHidden);
    }

    /**
     * 合并单元格随删列调整：左侧不变、右侧左移一位、跨列区间收缩一位
     */
    private static void shiftMergedRegions(Sheet sheet, int delCol) {
        List<CellRangeAddress> old =
                new ArrayList<CellRangeAddress>(sheet.getMergedRegions());
        // 先全部移除，避免修改过程中出现重叠校验异常
        for (int i = sheet.getMergedRegions().size() - 1; i >= 0; i--) {
            sheet.removeMergedRegion(i);
        }
        for (CellRangeAddress ra : old) {
            int fc = ra.getFirstColumn();
            int lc = ra.getLastColumn();
            int fr = ra.getFirstRow();
            int lr = ra.getLastRow();
            if (lc < delCol) {
                sheet.addMergedRegion(new CellRangeAddress(fr, lr, fc, lc));
            } else if (fc > delCol) {
                // 待删列在合并区域右侧, 合并区域整体向左移动一列
                sheet.addMergedRegion(new CellRangeAddress(fr, lr, fc - 1, lc - 1));
            } else if (fc == lc) {
                // 待删列本身就是单列合并区域，直接丢弃
                continue;
            } else {
                // 待删列在合并区域中 列开始不变 列结束向左移动一列
                sheet.addMergedRegion(new CellRangeAddress(fr, lr, fc, lc - 1));
            }
        }
    }

    /**
     * 复制单元格：样式、值、公式
     */
    private static void copyCell(Cell src, Cell dest) {
        dest.setCellStyle(src.getCellStyle());
        CellType type = src.getCellType();
        if (type == CellType.FORMULA) {
            dest.setCellFormula(src.getCellFormula());
            return;
        }
        switch (type) {
            case STRING:
                dest.setCellValue(src.getStringCellValue());
                break;
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(src)) {
                    dest.setCellValue(src.getDateCellValue());
                } else {
                    dest.setCellValue(src.getNumericCellValue());
                }
                break;
            case BOOLEAN:
                dest.setCellValue(src.getBooleanCellValue());
                break;
            case BLANK:
            default:
                dest.setBlank();
                break;
        }
    }

    /**
     * 扫描全表拿到真实最大列下标，-1 表示空表
     */
    private static int findMaxUsedColumnIndex(Sheet sheet) {
        int max = -1;
        int lastRow = sheet.getLastRowNum();
        for (int r = 0; r <= lastRow; r++) {
            Row row = sheet.getRow(r);
            if (row == null) {
                continue;
            }
            int last = row.getLastCellNum() - 1;
            if (last > max) {
                max = last;
            }
        }
        return max;
    }

    /**
     * 取表头文字，兼容字符串/数字/公式，用 DataFormatter 取显示值
     */
    private static String getHeaderText(Sheet sheet, int headerRowIndex, int colIndex) {
        Row row = sheet.getRow(headerRowIndex);
        if (row == null) {
            return null;
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            return null;
        }
        return new DataFormatter().formatCellValue(cell);
    }

    private static String normalize(String s) {
        return s == null ? "" : s.trim().replace(" ", "").replace("\u3000", "");
    }

}
