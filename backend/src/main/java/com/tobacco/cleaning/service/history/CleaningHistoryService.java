package com.tobacco.cleaning.service.history;

import com.tobacco.cleaning.vo.CleaningHistoryVO;
import com.tobacco.cleaning.vo.HistoryTimelineVO;

import java.time.LocalDateTime;
import java.util.List;

public interface CleaningHistoryService {
    
    List<CleaningHistoryVO> getHistoryByDeviceId(Long deviceId, LocalDateTime startTime, LocalDateTime endTime);
    
    HistoryTimelineVO getTimelineByDeviceId(Long deviceId, LocalDateTime startTime, LocalDateTime endTime);
    
    byte[] exportHistoryToExcel(Long deviceId, LocalDateTime startTime, LocalDateTime endTime);
    
    List<CleaningHistoryVO> getHistoryWithInspection(Long deviceId, LocalDateTime startTime, LocalDateTime endTime);
}
