package com.infoagg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.infoagg.entity.UserFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户收藏Mapper
 */
@Mapper
public interface UserFavoriteMapper extends BaseMapper<UserFavorite> {

    /**
     * 查询用户是否收藏某信息
     */
    UserFavorite selectByUserAndInfo(@Param("userId") Long userId, @Param("infoId") Long infoId);

    /**
     * 分页查询用户收藏列表（包含信息）
     */
    IPage<UserFavorite> selectByUserIdWithInfo(Page<UserFavorite> page, @Param("userId") Long userId);

    /**
     * 搜索用户收藏的笔记
     */
    IPage<UserFavorite> searchNotes(Page<UserFavorite> page, 
                                    @Param("userId") Long userId, 
                                    @Param("keyword") String keyword);
}
