package com.infoagg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.infoagg.entity.Reminder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 提醒Mapper
 */
@Mapper
public interface ReminderMapper extends BaseMapper<Reminder> {

    /**
     * 查询用户对某信息的提醒
     */
    Reminder selectByUserAndInfo(@Param("userId") Long userId, @Param("infoId") Long infoId);

    /**
     * 分页查询用户提醒列表（包含信息）
     */
    IPage<Reminder> selectByUserIdWithInfo(Page<Reminder> page, @Param("userId") Long userId);

    /**
     * 查询需要发送的提醒（当前时间在提醒时间之前且状态为未发送）
     */
    List<Reminder> selectPendingReminders(@Param("currentTime") LocalDateTime currentTime);

    /**
     * 查询用户日历中的提醒事项
     */
    List<Reminder> selectCalendarReminders(@Param("userId") Long userId,
                                           @Param("startDate") String startDate,
                                           @Param("endDate") String endDate);
}
