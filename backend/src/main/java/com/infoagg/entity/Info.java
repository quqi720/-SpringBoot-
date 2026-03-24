package com.infoagg.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 信息实体类
 */
@Data
@TableName(value = "info", autoResultMap = true)
public class Info {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 信息源ID
     */
    private Long sourceId;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 摘要
     */
    private String summary;

    /**
     * 原文链接
     */
    private String url;

    /**
     * URL哈希(用于去重)
     */
    private String urlHash;

    /**
     * 发布时间
     */
    private LocalDateTime publishTime;

    /**
     * 截止时间
     */
    private LocalDateTime deadline;

    /**
     * 标签(JSON数组)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> tags;

    /**
     * 浏览量
     */
    private Integer viewCount;

    /**
     * 收藏数
     */
    private Integer favoriteCount;

    /**
     * 是否置顶: 0-否, 1-是
     */
    private Integer isTop;

    /**
     * 状态: 0-隐藏, 1-正常
     */
    private Integer status;

    /**
     * 抓取时间
     */
    private LocalDateTime crawlTime;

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

    /**
     * 信息源（非数据库字段）
     */
    @TableField(exist = false)
    private InfoSource source;

    /**
     * 是否已收藏（非数据库字段）
     */
    @TableField(exist = false)
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private Boolean isFavorited;

    /**
     * 是否已设置提醒（非数据库字段）
     */
    @TableField(exist = false)
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private Boolean hasReminder;

    /**
     * 提醒ID（非数据库字段）
     */
    @TableField(exist = false)
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private Long reminderId;
}
