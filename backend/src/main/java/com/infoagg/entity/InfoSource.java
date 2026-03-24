package com.infoagg.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 信息源实体类
 */
@Data
@TableName("info_source")
public class InfoSource {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 信息源名称
     */
    private String name;

    /**
     * 信息源URL
     */
    private String url;

    /**
     * 图标URL
     */
    private String icon;

    /**
     * 描述
     */
    private String description;

    /**
     * 分类: competition/recruitment/notice
     */
    private String category;

    /**
     * 抓取频率(秒)
     */
    private Integer crawlFrequency;

    /**
     * 最后抓取时间
     */
    private LocalDateTime lastCrawlTime;

    /**
     * 状态: 0-禁用, 1-正常
     */
    private Integer status;

    /**
     * 标题选择器(CSS/XPath)
     */
    private String titleSelector;

    /**
     * 内容选择器(CSS/XPath)
     */
    private String contentSelector;

    /**
     * 时间选择器(CSS/XPath)
     */
    private String timeSelector;

    /**
     * 链接选择器(CSS/XPath)
     */
    private String linkSelector;

    /**
     * 列表项选择器(CSS/XPath)
     */
    private String listSelector;

    /**
     * 分页选择器(CSS/XPath)
     */
    private String paginationSelector;

    /**
     * 选择器类型: css/xpath
     */
    private String selectorType;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * 逻辑删除: 0-未删除, 1-已删除
     */
    @TableLogic
    private Integer deleted;
}
