package com.infoagg.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 提醒实体类
 */
@Data
@TableName("reminder")
public class Reminder {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 信息ID
     */
    private Long infoId;

    /**
     * 提醒时间
     */
    private LocalDateTime remindTime;

    /**
     * 提前天数
     */
    private Integer advanceDays;

    /**
     * 提醒方式: site/email/wechat
     */
    private String remindType;

    /**
     * 状态: 0-未发送, 1-已发送, 2-已取消
     */
    private Integer status;

    /**
     * 发送时间
     */
    private LocalDateTime sentTime;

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
     * 信息（非数据库字段）
     */
    @TableField(exist = false)
    private Info info;
}
