package com.tobacco.cleaning.service.report;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.entity.report.CleaningReport;
import com.tobacco.cleaning.vo.CleaningReportVO;

import java.util.List;

public interface CleaningReportService extends IService<CleaningReport> {
    
    Page<CleaningReport> pageQuery(PageQuery pageQuery, CleaningReport query);
    
    CleaningReportVO generateReport(Long taskId);
    
    byte[] generatePdf(Long reportId);
    
    CleaningReportVO getReportDetail(Long reportId);
    
    List<CleaningReport> getReportsByDeviceId(Long deviceId);
    
    boolean deleteReport(Long reportId);
}
