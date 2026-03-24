package com.infoagg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.infoagg.entity.UserSubscription;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户订阅Mapper
 */
@Mapper
public interface UserSubscriptionMapper extends BaseMapper<UserSubscription> {

    /**
     * 查询用户订阅列表（包含信息源信息）
     */
    List<UserSubscription> selectByUserIdWithSource(@Param("userId") Long userId);

    /**
     * 查询用户是否订阅某信息源
     */
    UserSubscription selectByUserAndSource(@Param("userId") Long userId, @Param("sourceId") Long sourceId);

    /**
     * 查询订阅某信息源的用户ID列表
     */
    List<Long> selectUserIdsBySourceId(@Param("sourceId") Long sourceId);
}
