package com.tobacco.cleaning.service.report.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itextpdf.text.DocumentException;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.entity.inspection.CleaningInspection;
import com.tobacco.cleaning.entity.inspection.InspectionResultDetail;
import com.tobacco.cleaning.entity.report.CleaningReport;
import com.tobacco.cleaning.entity.task.CleaningTask;
import com.tobacco.cleaning.entity.task.CleaningTaskRecord;
import com.tobacco.cleaning.exception.BusinessException;
import com.tobacco.cleaning.mapper.inspection.CleaningInspectionMapper;
import com.tobacco.cleaning.mapper.inspection.InspectionResultDetailMapper;
import com.tobacco.cleaning.mapper.report.CleaningReportMapper;
import com.tobacco.cleaning.mapper.task.CleaningTaskMapper;
import com.tobacco.cleaning.mapper.task.CleaningTaskRecordMapper;
import com.tobacco.cleaning.service.report.CleaningReportService;
import com.tobacco.cleaning.util.PdfGeneratorUtil;
import com.tobacco.cleaning.vo.CleaningReportVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CleaningReportServiceImpl extends ServiceImpl<CleaningReportMapper, CleaningReport> 
        implements CleaningReportService {

    private final CleaningTaskMapper taskMapper;
    private final CleaningInspectionMapper inspectionMapper;
    private final InspectionResultDetailMapper resultDetailMapper;
    private final CleaningTaskRecordMapper taskRecordMapper;
    private final PdfGeneratorUtil pdfGeneratorUtil;

    private static final DateTimeFormatter REPORT_CODE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Override
    public Page<CleaningReport> pageQuery(PageQuery pageQuery, CleaningReport query) {
        Page<CleaningReport> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        
        LambdaQueryWrapper<CleaningReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getDeviceId() != null, CleaningReport::getDeviceId, query.getDeviceId())
               .eq(query.getTaskId() != null, CleaningReport::getTaskId, query.getTaskId())
               .eq(query.getStatus() != null, CleaningReport::getStatus, query.getStatus())
               .like(StringUtils.hasText(query.getReportCode()), CleaningReport::getReportCode, query.getReportCode())
               .orderByDesc(CleaningReport::getCreateTime);

        return this.page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CleaningReportVO generateReport(Long taskId) {
        log.info("开始生成清洗报告, taskId={}", taskId);

        CleaningReport existingReport = baseMapper.selectByTaskId(taskId);
        if (existingReport != null) {
            log.info("报告已存在, taskId={}, reportId={}", taskId, existingReport.getId());
            return getReportDetail(existingReport.getId());
        }

        CleaningTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }

        CleaningInspection inspection = inspectionMapper.selectOne(
            new LambdaQueryWrapper<CleaningInspection>()
                .eq(CleaningInspection::getTaskId, taskId)
                .orderByDesc(CleaningInspection::getCreateTime)
                .last("LIMIT 1")
        );

        List<InspectionResultDetail> resultDetails = new ArrayList<>();
        if (inspection != null) {
            resultDetails = resultDetailMapper.selectList(
                new LambdaQueryWrapper<InspectionResultDetail>()
                    .eq(InspectionResultDetail::getInspectionId, inspection.getId())
            );
        }

        List<CleaningTaskRecord> taskRecords = taskRecordMapper.selectList(
            new LambdaQueryWrapper<CleaningTaskRecord>()
                .eq(CleaningTaskRecord::getTaskId, taskId)
                .orderByAsc(CleaningTaskRecord::getCreateTime)
        );

        CleaningReport report = buildReport(task, inspection, taskRecords);
        report.setStatus(CleaningReport.STATUS_GENERATED);
        this.save(report);

        log.info("报告生成成功, reportId={}, reportCode={}", report.getId(), report.getReportCode());

        return convertToVO(report, inspection, resultDetails, taskRecords);
    }

    @Override
    public byte[] generatePdf(Long reportId) {
        CleaningReportVO reportVO = getReportDetail(reportId);
        
        try {
            return pdfGeneratorUtil.generateCleaningReport(reportVO);
        } catch (DocumentException | IOException e) {
            log.error("生成PDF失败, reportId={}", reportId, e);
            throw new BusinessException("生成PDF失败: " + e.getMessage());
        }
    }

    @Override
    public CleaningReportVO getReportDetail(Long reportId) {
        CleaningReport report = this.getById(reportId);
        if (report == null) {
            throw new BusinessException("报告不存在");
        }

        CleaningInspection inspection = null;
        List<InspectionResultDetail> resultDetails = new ArrayList<>();
        
        if (report.getInspectionId() != null) {
            inspection = inspectionMapper.selectById(report.getInspectionId());
            resultDetails = resultDetailMapper.selectList(
                new LambdaQueryWrapper<InspectionResultDetail>()
                    .eq(InspectionResultDetail::getInspectionId, report.getInspectionId())
            );
        }

        List<CleaningTaskRecord> taskRecords = new ArrayList<>();
        if (report.getTaskId() != null) {
            taskRecords = taskRecordMapper.selectList(
                new LambdaQueryWrapper<CleaningTaskRecord>()
                    .eq(CleaningTaskRecord::getTaskId, report.getTaskId())
                    .orderByAsc(CleaningTaskRecord::getCreateTime)
            );
        }

        return convertToVO(report, inspection, resultDetails, taskRecords);
    }

    @Override
    public List<CleaningReport> getReportsByDeviceId(Long deviceId) {
        return baseMapper.selectByDeviceId(deviceId);
    }

    @Override
    public boolean deleteReport(Long reportId) {
        return this.removeById(reportId);
    }

    private CleaningReport buildReport(CleaningTask task, CleaningInspection inspection, 
                                        List<CleaningTaskRecord> taskRecords) {
        CleaningReport report = new CleaningReport();
        report.setReportCode("RPT" + LocalDateTime.now().format(REPORT_CODE_FORMATTER));
        report.setTaskId(task.getId());
        report.setDeviceId(task.getDeviceId());
        report.setDeviceName(task.getDeviceName());
        report.setDeviceCode(task.getDeviceCode() != null ? task.getDeviceCode() : "");
        report.setCleaningStartTime(task.getActualStartTime());
        report.setCleaningEndTime(task.getActualEndTime());
        report.setExecutorName(task.getExecutorName());

        if (inspection != null) {
            report.setInspectionId(inspection.getId());
            report.setInspectionResult(inspection.getOverallResult());
            report.setPassRate(inspection.getPassRate());
        }

        if (!CollectionUtils.isEmpty(taskRecords)) {
            StringBuilder agents = new StringBuilder();
            StringBuilder tools = new StringBuilder();
            
            for (CleaningTaskRecord record : taskRecords) {
                if (StringUtils.hasText(record.getCleaningAgentUsed())) {
                    if (agents.length() > 0) agents.append(", ");
                    agents.append(record.getCleaningAgentUsed());
                }
                if (StringUtils.hasText(record.getToolsUsed())) {
                    if (tools.length() > 0) tools.append(", ");
                    tools.append(record.getToolsUsed());
                }
            }
            
            report.setCleaningAgents(agents.toString());
            report.setTools(tools.toString());
        }

        report.setStatus(CleaningReport.STATUS_GENERATING);
        report.setCreateTime(LocalDateTime.now());

        return report;
    }

    private CleaningReportVO convertToVO(CleaningReport report, CleaningInspection inspection,
                                           List<InspectionResultDetail> resultDetails,
                                           List<CleaningTaskRecord> taskRecords) {
        CleaningReportVO.CleaningReportVOBuilder builder = CleaningReportVO.builder();
        
        builder.id(report.getId())
               .reportCode(report.getReportCode())
               .taskId(report.getTaskId())
               .deviceId(report.getDeviceId())
               .deviceName(report.getDeviceName())
               .deviceCode(report.getDeviceCode())
               .cleaningStartTime(report.getCleaningStartTime())
               .cleaningEndTime(report.getCleaningEndTime())
               .executorName(report.getExecutorName())
               .inspectionId(report.getInspectionId())
               .inspectionResult(report.getInspectionResult())
               .passRate(report.getPassRate())
               .tools(report.getTools())
               .remark(report.getRemark())
               .pdfPath(report.getPdfPath())
               .status(report.getStatus())
               .createTime(report.getCreateTime());

        if (report.getInspectionResult() != null) {
            builder.inspectionResultText(report.getInspectionResult() == 1 ? "合格" : "不合格");
        }
        
        if (report.getStatus() != null) {
            switch (report.getStatus()) {
                case CleaningReport.STATUS_GENERATING:
                    builder.statusText("生成中");
                    break;
                case CleaningReport.STATUS_GENERATED:
                    builder.statusText("已生成");
                    break;
                case CleaningReport.STATUS_FAILED:
                    builder.statusText("生成失败");
                    break;
                default:
                    builder.statusText("未知");
            }
        }

        List<CleaningReportVO.InspectionItemVO> itemList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(resultDetails)) {
            for (InspectionResultDetail detail : resultDetails) {
                itemList.add(CleaningReportVO.InspectionItemVO.builder()
                    .itemName(detail.getItemName())
                    .inspectionValue(detail.getInspectionValue())
                    .inspectionResult(detail.getInspectionResult() != null ? 
                        (detail.getInspectionResult() == 1 ? "合格" : "不合格") : "未知")
                    .remark(detail.getRemark())
                    .build());
            }
        }
        builder.inspectionItemList(itemList);

        List<CleaningReportVO.CleaningAgentVO> agentList = new ArrayList<>();
        if (StringUtils.hasText(report.getCleaningAgents())) {
            String[] agents = report.getCleaningAgents().split(",");
            for (String agent : agents) {
                agentList.add(CleaningReportVO.CleaningAgentVO.builder()
                    .agentName(agent.trim())
                    .batchNo("-")
                    .quantity("-")
                    .unit("-")
                    .build());
            }
        }
        builder.cleaningAgentList(agentList);

        return builder.build();
    }
}
