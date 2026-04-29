package com.tobacco.cleaning.mapper.task;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tobacco.cleaning.entity.task.CleaningTask;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CleaningTaskMapper extends BaseMapper<CleaningTask> {
}
