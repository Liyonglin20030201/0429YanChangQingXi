package com.tobacco.cleaning.controller.history;

import com.tobacco.cleaning.common.Result;
import com.tobacco.cleaning.service.history.CleaningHistoryService;
import com.tobacco.cleaning.vo.CleaningHistoryVO;
import com.tobacco.cleaning.vo.HistoryTimelineVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

@Api(tags = "设备清洗历史追溯")
@RestController
@RequestMapping("/history")
@RequiredArgsConstructor
public class CleaningHistoryController {

    private final CleaningHistoryService cleaningHistoryService;

    @ApiOperation("获取设备清洗历史列表")
    @GetMapping("/list/{deviceId}")
    @PreAuthorize("hasAuthority('history:view')")
    public Result<List<CleaningHistoryVO>> getHistoryList(
            @PathVariable Long deviceId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        List<CleaningHistoryVO> historyList = cleaningHistoryService.getHistoryWithInspection(deviceId, startTime, endTime);
        return Result.success(historyList);
    }

    @ApiOperation("获取设备清洗历史时间线")
    @GetMapping("/timeline/{deviceId}")
    @PreAuthorize("hasAuthority('history:view')")
    public Result<HistoryTimelineVO> getTimeline(
            @PathVariable Long deviceId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        HistoryTimelineVO timeline = cleaningHistoryService.getTimelineByDeviceId(deviceId, startTime, endTime);
        return Result.success(timeline);
    }

    @ApiOperation("导出设备清洗历史Excel")
    @GetMapping("/export/{deviceId}")
    @PreAuthorize("hasAuthority('history:export')")
    public ResponseEntity<byte[]> exportHistory(
            @PathVariable Long deviceId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        byte[] excelBytes = cleaningHistoryService.exportHistoryToExcel(deviceId, startTime, endTime);
        
        String fileName = "设备清洗历史_设备" + deviceId + "_" + 
            LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx";
        
        String encodedFileName;
        try {
            encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name())
                .replaceAll("\\+", "%20");
        } catch (Exception e) {
            encodedFileName = fileName;
        }

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName)
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(excelBytes);
    }
}
