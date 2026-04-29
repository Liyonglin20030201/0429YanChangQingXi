package com.tobacco.cleaning.util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import com.tobacco.cleaning.vo.CleaningReportVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

@Slf4j
@Component
public class PdfGeneratorUtil {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Font TITLE_FONT;
    private static final Font HEADER_FONT;
    private static final Font CONTENT_FONT;
    private static final Font BOLD_FONT;

    static {
        try {
            BaseFont bfChinese = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
            TITLE_FONT = new Font(bfChinese, 20, Font.BOLD, BaseColor.BLACK);
            HEADER_FONT = new Font(bfChinese, 14, Font.BOLD, BaseColor.BLACK);
            CONTENT_FONT = new Font(bfChinese, 12, Font.NORMAL, BaseColor.BLACK);
            BOLD_FONT = new Font(bfChinese, 12, Font.BOLD, BaseColor.BLACK);
        } catch (Exception e) {
            log.error("初始化PDF字体失败", e);
            throw new RuntimeException("初始化PDF字体失败", e);
        }
    }

    public byte[] generateCleaningReport(CleaningReportVO report) throws DocumentException, IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        
        Document document = new Document(PageSize.A4, 50, 50, 50, 50);
        PdfWriter.getInstance(document, outputStream);
        
        document.open();
        
        addTitle(document, report);
        addDeviceInfo(document, report);
        addCleaningInfo(document, report);
        addInspectionResult(document, report);
        addCleaningAgents(document, report);
        addSignature(document, report);
        
        document.close();
        
        return outputStream.toByteArray();
    }

    private void addTitle(Document document, CleaningReportVO report) throws DocumentException {
        Paragraph title = new Paragraph("设备清洗检验报告", TITLE_FONT);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        
        Paragraph reportCode = new Paragraph("报告编号: " + (report.getReportCode() != null ? report.getReportCode() : ""), CONTENT_FONT);
        reportCode.setAlignment(Element.ALIGN_RIGHT);
        reportCode.setSpacingBefore(10);
        document.add(reportCode);
        
        addSeparator(document);
    }

    private void addDeviceInfo(Document document, CleaningReportVO report) throws DocumentException {
        Paragraph sectionTitle = new Paragraph("一、设备基本信息", HEADER_FONT);
        sectionTitle.setSpacingBefore(20);
        sectionTitle.setSpacingAfter(10);
        document.add(sectionTitle);

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);

        float[] columnWidths = {25, 25, 25, 25};
        table.setWidths(columnWidths);

        addTableCell(table, "设备名称", true);
        addTableCell(table, report.getDeviceName() != null ? report.getDeviceName() : "-", false);
        addTableCell(table, "设备编号", true);
        addTableCell(table, report.getDeviceCode() != null ? report.getDeviceCode() : "-", false);

        document.add(table);
    }

    private void addCleaningInfo(Document document, CleaningReportVO report) throws DocumentException {
        Paragraph sectionTitle = new Paragraph("二、清洗执行信息", HEADER_FONT);
        sectionTitle.setSpacingBefore(20);
        sectionTitle.setSpacingAfter(10);
        document.add(sectionTitle);

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);

        float[] columnWidths = {25, 25, 25, 25};
        table.setWidths(columnWidths);

        addTableCell(table, "清洗开始时间", true);
        addTableCell(table, report.getCleaningStartTime() != null ? 
                report.getCleaningStartTime().format(DATE_FORMATTER) : "-", false);
        addTableCell(table, "清洗结束时间", true);
        addTableCell(table, report.getCleaningEndTime() != null ? 
                report.getCleaningEndTime().format(DATE_FORMATTER) : "-", false);

        addTableCell(table, "执行人员", true);
        addTableCell(table, report.getExecutorName() != null ? report.getExecutorName() : "-", false);
        addTableCell(table, "使用工具", true);
        addTableCell(table, report.getTools() != null ? report.getTools() : "-", false);

        document.add(table);
    }

    private void addInspectionResult(Document document, CleaningReportVO report) throws DocumentException {
        Paragraph sectionTitle = new Paragraph("三、质量检验结果", HEADER_FONT);
        sectionTitle.setSpacingBefore(20);
        sectionTitle.setSpacingAfter(10);
        document.add(sectionTitle);

        String resultText = getInspectionResultText(report.getInspectionResult());
        BaseColor resultColor = getInspectionResultColor(report.getInspectionResult());
        Font resultFont = new Font(CONTENT_FONT.getBaseFont(), 12, Font.BOLD, resultColor);
        
        Paragraph result = new Paragraph("检验结论: " + resultText, resultFont);
        result.setSpacingAfter(10);
        document.add(result);

        Paragraph passRate = new Paragraph();
        passRate.add(new Chunk("合格率: ", BOLD_FONT));
        passRate.add(new Chunk((report.getPassRate() != null ? report.getPassRate() : BigDecimal.ZERO) + "%", CONTENT_FONT));
        passRate.setSpacingAfter(15);
        document.add(passRate);

        if (report.getInspectionItemList() != null && !report.getInspectionItemList().isEmpty()) {
            Paragraph itemsTitle = new Paragraph("检验项目明细:", BOLD_FONT);
            itemsTitle.setSpacingBefore(10);
            document.add(itemsTitle);

            PdfPTable itemTable = new PdfPTable(4);
            itemTable.setWidthPercentage(100);
            itemTable.setSpacingBefore(10);

            float[] itemColumnWidths = {30, 25, 25, 20};
            itemTable.setWidths(itemColumnWidths);

            addTableCell(itemTable, "检验项目", true);
            addTableCell(itemTable, "检验值", true);
            addTableCell(itemTable, "检验结果", true);
            addTableCell(itemTable, "备注", true);

            for (CleaningReportVO.InspectionItemVO item : report.getInspectionItemList()) {
                addTableCell(itemTable, item.getItemName() != null ? item.getItemName() : "-", false);
                addTableCell(itemTable, item.getInspectionValue() != null ? item.getInspectionValue() : "-", false);
                
                String itemResult = item.getInspectionResult() != null ? item.getInspectionResult() : "-";
                boolean isPass = "合格".equals(itemResult) || "1".equals(itemResult);
                addTableCell(itemTable, itemResult, false, isPass ? BaseColor.GREEN : BaseColor.RED);
                
                addTableCell(itemTable, item.getRemark() != null ? item.getRemark() : "-", false);
            }

            document.add(itemTable);
        }
    }

    private void addCleaningAgents(Document document, CleaningReportVO report) throws DocumentException {
        Paragraph sectionTitle = new Paragraph("四、清洗剂使用记录", HEADER_FONT);
        sectionTitle.setSpacingBefore(20);
        sectionTitle.setSpacingAfter(10);
        document.add(sectionTitle);

        if (report.getCleaningAgentList() != null && !report.getCleaningAgentList().isEmpty()) {
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10);

            float[] columnWidths = {30, 25, 25, 20};
            table.setWidths(columnWidths);

            addTableCell(table, "清洗剂名称", true);
            addTableCell(table, "批次号", true);
            addTableCell(table, "使用量", true);
            addTableCell(table, "单位", true);

            for (CleaningReportVO.CleaningAgentVO agent : report.getCleaningAgentList()) {
                addTableCell(table, agent.getAgentName() != null ? agent.getAgentName() : "-", false);
                addTableCell(table, agent.getBatchNo() != null ? agent.getBatchNo() : "-", false);
                addTableCell(table, agent.getQuantity() != null ? agent.getQuantity() : "-", false);
                addTableCell(table, agent.getUnit() != null ? agent.getUnit() : "-", false);
            }

            document.add(table);
        } else {
            Paragraph noData = new Paragraph("无清洗剂使用记录", CONTENT_FONT);
            document.add(noData);
        }
    }

    private void addSignature(Document document, CleaningReportVO report) throws DocumentException {
        addSeparator(document);
        
        Paragraph remarkTitle = new Paragraph("备注:", BOLD_FONT);
        remarkTitle.setSpacingBefore(20);
        document.add(remarkTitle);

        Paragraph remark = new Paragraph(report.getRemark() != null ? report.getRemark() : "无", CONTENT_FONT);
        remark.setSpacingBefore(5);
        document.add(remark);

        Paragraph generatedAt = new Paragraph();
        generatedAt.setAlignment(Element.ALIGN_RIGHT);
        generatedAt.setSpacingBefore(50);
        generatedAt.add(new Chunk("报告生成时间: " + 
                (report.getCreateTime() != null ? report.getCreateTime().format(DATE_FORMATTER) : ""), CONTENT_FONT));
        document.add(generatedAt);
    }

    private void addSeparator(Document document) throws DocumentException {
        LineSeparator separator = new LineSeparator();
        separator.setLineColor(BaseColor.LIGHT_GRAY);
        Paragraph separatorPara = new Paragraph();
        separatorPara.add(new Chunk(separator));
        separatorPara.setSpacingBefore(20);
        separatorPara.setSpacingAfter(20);
        document.add(separatorPara);
    }

    private void addTableCell(PdfPTable table, String content, boolean isHeader) throws DocumentException {
        addTableCell(table, content, isHeader, BaseColor.BLACK);
    }

    private void addTableCell(PdfPTable table, String content, boolean isHeader, BaseColor textColor) throws DocumentException {
        Font font = isHeader ? BOLD_FONT : CONTENT_FONT;
        if (textColor != BaseColor.BLACK) {
            font = new Font(font.getBaseFont(), font.getSize(), font.getStyle(), textColor);
        }
        
        PdfPCell cell = new PdfPCell(new Phrase(content, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(8);
        
        if (isHeader) {
            cell.setBackgroundColor(new BaseColor(240, 240, 240));
        }
        
        table.addCell(cell);
    }

    private String getInspectionResultText(Integer result) {
        if (result == null) return "未知";
        switch (result) {
            case 1: return "合格";
            case 0: return "不合格";
            default: return "未知";
        }
    }

    private BaseColor getInspectionResultColor(Integer result) {
        if (result == null) return BaseColor.GRAY;
        switch (result) {
            case 1: return BaseColor.GREEN;
            case 0: return BaseColor.RED;
            default: return BaseColor.GRAY;
        }
    }
}
