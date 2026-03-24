package com.infoagg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.infoagg.entity.Info;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 信息Mapper
 */
@Mapper
public interface InfoMapper extends BaseMapper<Info> {

    /**
     * 根据URL哈希查询
     */
    Info selectByUrlHash(@Param("urlHash") String urlHash);

    /**
     * 分页查询信息列表（包含来源信息）
     */
    IPage<Info> selectInfoPage(Page<Info> page,
                               @Param("sourceId") Long sourceId,
                               @Param("category") String category,
                               @Param("tag") String tag,
                               @Param("keyword") String keyword,
                               @Param("startTime") String startTime,
                               @Param("endTime") String endTime);

    /**
     * 查询用户订阅的信息列表
     */
    IPage<Info> selectSubscribedInfoPage(Page<Info> page,
                                         @Param("userId") Long userId,
                                         @Param("category") String category,
                                         @Param("tag") String tag);

    /**
     * 根据标签推荐相似信息
     */
    List<Info> selectRecommendByTags(@Param("tags") List<String> tags,
                                     @Param("excludeId") Long excludeId,
                                     @Param("limit") Integer limit);

    /**
     * 全文搜索
     */
    IPage<Info> fullTextSearch(Page<Info> page,
                               @Param("keyword") String keyword);

    /**
     * 增加浏览量
     */
    int incrementViewCount(@Param("id") Long id);

    /**
     * 增加收藏数
     */
    int incrementFavoriteCount(@Param("id") Long id);

    /**
     * 减少收藏数
     */
    int decrementFavoriteCount(@Param("id") Long id);

    /**
     * 分页查询用户收藏的信息列表
     */
    IPage<Info> selectUserFavorites(Page<Info> page, @Param("userId") Long userId);
}
