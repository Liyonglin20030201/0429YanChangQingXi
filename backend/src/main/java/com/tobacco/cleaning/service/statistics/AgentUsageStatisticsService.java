package com.tobacco.cleaning.service.statistics;

import com.tobacco.cleaning.dto.AgentStatisticsQueryDTO;
import com.tobacco.cleaning.vo.AgentStatisticsVO;

public interface AgentUsageStatisticsService {
    
    AgentStatisticsVO getStatistics(AgentStatisticsQueryDTO query);
    
    AgentStatisticsVO getTrendChart(AgentStatisticsQueryDTO query);
    
    AgentStatisticsVO getCostChart(AgentStatisticsQueryDTO query);
}
