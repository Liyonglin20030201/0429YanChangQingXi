package com.tobacco.cleaning.util;

import com.tobacco.cleaning.vo.CleaningHistoryVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Component
public class ExcelExportUtil {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_ONLY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public byte[] exportCleaningHistory(String deviceName, String deviceCode, 
                                          LocalDateTime startTime, LocalDateTime endTime,
                                          List<CleaningHistoryVO> historyList) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("清洗历史记录");
            
            createHeaderRow(workbook, sheet);
            createDataRows(workbook, sheet, historyList);
            
            for (int i = 0; i < 12; i++) {
                sheet.autoSizeColumn(i);
                sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1000);
            }

            Sheet summarySheet = workbook.createSheet("统计汇总");
            createSummarySheet(workbook, summarySheet, deviceName, deviceCode, startTime, endTime, historyList);
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            
            return outputStream.toByteArray();
        }
    }

    private void createHeaderRow(Workbook workbook, Sheet sheet) {
        Row headerRow = sheet.createRow(0);
        
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        String[] headers = {
            "序号", "清洗日期", "任务名称", "清洗类型", "开始时间", "结束时间",
            "执行人员", "用时(分钟)", "检验结果", "合格率(%)", "使用清洗剂", "备注"
        };

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
    }

    private void createDataRows(Workbook workbook, Sheet sheet, List<CleaningHistoryVO> historyList) {
        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setAlignment(HorizontalAlignment.CENTER);
        dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        dataStyle.setBorderBottom(BorderStyle.THIN);
        dataStyle.setBorderTop(BorderStyle.THIN);
        dataStyle.setBorderLeft(BorderStyle.THIN);
        dataStyle.setBorderRight(BorderStyle.THIN);

        CellStyle passStyle = workbook.createCellStyle();
        passStyle.cloneStyleFrom(dataStyle);
        passStyle.setFillForegroundColor(IndexedColors.GREEN.getIndex());
        passStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle failStyle = workbook.createCellStyle();
        failStyle.cloneStyleFrom(dataStyle);
        failStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
        failStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        int rowNum = 1;
        for (CleaningHistoryVO history : historyList) {
            Row row = sheet.createRow(rowNum++);
            
            int cellIndex = 0;
            
            createCell(row, cellIndex++, rowNum - 1, dataStyle);
            createCell(row, cellIndex++, formatDateOnly(history.getStartTime()), dataStyle);
            createCell(row, cellIndex++, history.getTaskName() != null ? history.getTaskName() : "-", dataStyle);
            createCell(row, cellIndex++, history.getCleaningTypeText() != null ? history.getCleaningTypeText() : "-", dataStyle);
            createCell(row, cellIndex++, formatDateTime(history.getStartTime()), dataStyle);
            createCell(row, cellIndex++, formatDateTime(history.getEndTime()), dataStyle);
            createCell(row, cellIndex++, history.getExecutorName() != null ? history.getExecutorName() : "-", dataStyle);
            createCell(row, cellIndex++, history.getDurationMinutes() != null ? history.getDurationMinutes().toString() : "-", dataStyle);

            String resultText = "-";
            CellStyle resultStyle = dataStyle;
            if (history.getInspectionInfo() != null) {
                resultText = history.getInspectionInfo().getOverallResultText() != null 
                    ? history.getInspectionInfo().getOverallResultText() : "-";
                if ("合格".equals(resultText)) {
                    resultStyle = passStyle;
                } else if ("不合格".equals(resultText)) {
                    resultStyle = failStyle;
                }
            }
            createCell(row, cellIndex++, resultText, resultStyle);

            String passRate = "-";
            if (history.getInspectionInfo() != null && history.getInspectionInfo().getPassRate() != null) {
                passRate = history.getInspectionInfo().getPassRate().toString() + "%";
            }
            createCell(row, cellIndex++, passRate, dataStyle);

            StringBuilder agentsBuilder = new StringBuilder();
            if (history.getCleaningAgents() != null && !history.getCleaningAgents().isEmpty()) {
                for (CleaningHistoryVO.CleaningAgentUsage agent : history.getCleaningAgents()) {
                    if (agentsBuilder.length() > 0) agentsBuilder.append("、");
                    agentsBuilder.append(agent.getAgentName() != null ? agent.getAgentName() : "");
                    if (agent.getQuantity() != null) {
                        agentsBuilder.append("(").append(agent.getQuantity());
                        if (agent.getUnit() != null) agentsBuilder.append(agent.getUnit());
                        agentsBuilder.append(")");
                    }
                }
            }
            createCell(row, cellIndex++, agentsBuilder.length() > 0 ? agentsBuilder.toString() : "-", dataStyle);

            createCell(row, cellIndex, history.getRemark() != null ? history.getRemark() : "-", dataStyle);
        }
    }

    private void createSummarySheet(Workbook workbook, Sheet sheet, String deviceName, String deviceCode,
                                     LocalDateTime startTime, LocalDateTime endTime,
                                     List<CleaningHistoryVO> historyList) {
        CellStyle titleStyle = workbook.createCellStyle();
        titleStyle.setAlignment(HorizontalAlignment.CENTER);
        Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 14);
        titleStyle.setFont(titleFont);

        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        int rowNum = 0;
        
        Row titleRow = sheet.createRow(rowNum++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("设备清洗历史统计汇总");
        titleCell.setCellStyle(titleStyle);

        rowNum++;

        Row deviceInfoRow = sheet.createRow(rowNum++);
        deviceInfoRow.createCell(0).setCellValue("设备名称:");
        deviceInfoRow.createCell(1).setCellValue(deviceName != null ? deviceName : "-");
        
        deviceInfoRow = sheet.createRow(rowNum++);
        deviceInfoRow.createCell(0).setCellValue("设备编号:");
        deviceInfoRow.createCell(1).setCellValue(deviceCode != null ? deviceCode : "-");
        
        deviceInfoRow = sheet.createRow(rowNum++);
        deviceInfoRow.createCell(0).setCellValue("统计时间:");
        deviceInfoRow.createCell(1).setCellValue(
            (startTime != null ? formatDateOnly(startTime) : "") + " 至 " + 
            (endTime != null ? formatDateOnly(endTime) : "")
        );

        rowNum++;

        Row statsHeaderRow = sheet.createRow(rowNum++);
        statsHeaderRow.createCell(0).setCellValue("统计项");
        statsHeaderRow.createCell(1).setCellValue("数值");
        statsHeaderRow.getCell(0).setCellStyle(headerStyle);
        statsHeaderRow.getCell(1).setCellStyle(headerStyle);

        int totalCount = historyList.size();
        long passCount = historyList.stream()
            .filter(h -> h.getInspectionInfo() != null 
                && h.getInspectionInfo().getOverallResult() != null 
                && h.getInspectionInfo().getOverallResult() == 1)
            .count();
        long failCount = historyList.stream()
            .filter(h -> h.getInspectionInfo() != null 
                && h.getInspectionInfo().getOverallResult() != null 
                && h.getInspectionInfo().getOverallResult() == 0)
            .count();

        addStatRow(sheet, rowNum++, "总清洗次数", String.valueOf(totalCount));
        addStatRow(sheet, rowNum++, "合格次数", String.valueOf(passCount));
        addStatRow(sheet, rowNum++, "不合格次数", String.valueOf(failCount));
        
        if (totalCount > 0) {
            BigDecimal avgPassRate = historyList.stream()
                .filter(h -> h.getInspectionInfo() != null && h.getInspectionInfo().getPassRate() != null)
                .map(h -> h.getInspectionInfo().getPassRate())
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(totalCount), 2, BigDecimal.ROUND_HALF_UP);
            addStatRow(sheet, rowNum++, "平均合格率", avgPassRate + "%");
        }

        long totalMinutes = historyList.stream()
            .filter(h -> h.getDurationMinutes() != null)
            .mapToLong(CleaningHistoryVO::getDurationMinutes)
            .sum();
        addStatRow(sheet, rowNum++, "总耗时(分钟)", String.valueOf(totalMinutes));
        
        if (totalCount > 0) {
            addStatRow(sheet, rowNum++, "平均每次耗时(分钟)", 
                String.valueOf(totalMinutes / totalCount));
        }

        for (int i = 0; i < 3; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private void addStatRow(Sheet sheet, int rowNum, String key, String value) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(key);
        row.createCell(1).setCellValue(value);
    }

    private void createCell(Row row, int index, Object value, CellStyle style) {
        Cell cell = row.createCell(index);
        if (value instanceof String) {
            cell.setCellValue((String) value);
        } else if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else if (value != null) {
            cell.setCellValue(value.toString());
        }
        cell.setCellStyle(style);
    }

    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return "-";
        return dateTime.format(DATE_FORMATTER);
    }

    private String formatDateOnly(LocalDateTime dateTime) {
        if (dateTime == null) return "-";
        return dateTime.format(DATE_ONLY_FORMATTER);
    }
}
