package com.infoagg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.infoagg.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 站内消息Mapper
 */
@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {

    /**
     * 统计用户未读消息数
     */
    int countUnread(@Param("userId") Long userId);

    /**
     * 标记用户所有消息为已读
     */
    int markAllAsRead(@Param("userId") Long userId);
}
