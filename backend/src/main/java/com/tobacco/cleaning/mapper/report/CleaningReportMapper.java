package com.tobacco.cleaning.mapper.report;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tobacco.cleaning.entity.report.CleaningReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CleaningReportMapper extends BaseMapper<CleaningReport> {

    @Select("SELECT * FROM cleaning_report WHERE task_id = #{taskId} AND is_deleted = 0")
    CleaningReport selectByTaskId(@Param("taskId") Long taskId);

    @Select("SELECT * FROM cleaning_report WHERE device_id = #{deviceId} AND is_deleted = 0 ORDER BY create_time DESC")
    List<CleaningReport> selectByDeviceId(@Param("deviceId") Long deviceId);

    @Select("SELECT * FROM cleaning_report WHERE is_deleted = 0 ORDER BY create_time DESC LIMIT #{limit}")
    List<CleaningReport> selectRecentReports(@Param("limit") int limit);
}
