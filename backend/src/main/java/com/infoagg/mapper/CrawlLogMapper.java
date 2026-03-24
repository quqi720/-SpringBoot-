package com.infoagg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.infoagg.entity.CrawlLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 爬虫日志Mapper
 */
@Mapper
public interface CrawlLogMapper extends BaseMapper<CrawlLog> {

    /**
     * 分页查询爬虫日志（包含信息源名称）
     */
    IPage<CrawlLog> selectPageWithSourceName(Page<CrawlLog> page, @Param("sourceId") Long sourceId);
}
