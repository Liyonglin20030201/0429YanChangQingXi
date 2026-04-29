package com.tobacco.cleaning.controller.report;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.common.Result;
import com.tobacco.cleaning.entity.report.CleaningReport;
import com.tobacco.cleaning.service.report.CleaningReportService;
import com.tobacco.cleaning.vo.CleaningReportVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Api(tags = "清洗报告管理")
@RestController
@RequestMapping("/report")
@RequiredArgsConstructor
public class CleaningReportController {

    private final CleaningReportService cleaningReportService;

    @ApiOperation("分页查询报告列表")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('report:view')")
    public Result<Page<CleaningReport>> page(PageQuery pageQuery, CleaningReport query) {
        Page<CleaningReport> page = cleaningReportService.pageQuery(pageQuery, query);
        return Result.success(page);
    }

    @ApiOperation("获取报告详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('report:view')")
    public Result<CleaningReportVO> getById(@PathVariable Long id) {
        CleaningReportVO report = cleaningReportService.getReportDetail(id);
        return Result.success(report);
    }

    @ApiOperation("根据任务ID生成报告")
    @PostMapping("/generate/{taskId}")
    @PreAuthorize("hasAuthority('report:add')")
    public Result<CleaningReportVO> generateReport(@PathVariable Long taskId) {
        CleaningReportVO report = cleaningReportService.generateReport(taskId);
        return Result.success("报告生成成功", report);
    }

    @ApiOperation("下载PDF报告")
    @GetMapping("/download/{id}")
    @PreAuthorize("hasAuthority('report:view')")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        byte[] pdfBytes = cleaningReportService.generatePdf(id);
        CleaningReportVO report = cleaningReportService.getReportDetail(id);
        
        String fileName = "清洗报告_" + report.getReportCode() + "_" + 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".pdf";
        
        String encodedFileName;
        try {
            encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name())
                .replaceAll("\\+", "%20");
        } catch (Exception e) {
            encodedFileName = fileName;
        }

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName)
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes);
    }

    @ApiOperation("打印预览（获取报告数据供前端渲染）")
    @GetMapping("/preview/{id}")
    @PreAuthorize("hasAuthority('report:view')")
    public Result<CleaningReportVO> preview(@PathVariable Long id) {
        CleaningReportVO report = cleaningReportService.getReportDetail(id);
        return Result.success(report);
    }

    @ApiOperation("获取设备的历史报告列表")
    @GetMapping("/device/{deviceId}")
    @PreAuthorize("hasAuthority('report:view')")
    public Result<List<CleaningReport>> getReportsByDeviceId(@PathVariable Long deviceId) {
        List<CleaningReport> reports = cleaningReportService.getReportsByDeviceId(deviceId);
        return Result.success(reports);
    }

    @ApiOperation("删除报告")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('report:delete')")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = cleaningReportService.deleteReport(id);
        return success ? Result.success("删除成功", true) : Result.error("删除失败");
    }
}
