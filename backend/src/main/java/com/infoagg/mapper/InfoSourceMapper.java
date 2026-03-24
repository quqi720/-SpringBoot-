package com.infoagg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.infoagg.entity.InfoSource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 信息源Mapper
 */
@Mapper
public interface InfoSourceMapper extends BaseMapper<InfoSource> {

    /**
     * 查询需要抓取的信息源
     */
    List<InfoSource> selectNeedCrawl(@Param("currentTime") LocalDateTime currentTime);

    /**
     * 更新最后抓取时间
     */
    int updateLastCrawlTime(@Param("id") Long id, @Param("lastCrawlTime") LocalDateTime lastCrawlTime);

    /**
     * 按分类统计信息源数量
     */
    List<InfoSource> selectByCategory(@Param("category") String category);
}
