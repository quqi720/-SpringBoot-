package com.infoagg.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.infoagg.common.PageResult;
import com.infoagg.common.Result;
import com.infoagg.entity.Reminder;
import com.infoagg.service.ReminderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 提醒控制器
 */
@Tag(name = "提醒接口")
@RestController
@RequestMapping("/reminder")
public class ReminderController {

    @Autowired
    private ReminderService reminderService;

    @Operation(summary = "设置提醒")
    @PostMapping("/set")
    public Result<Reminder> setReminder(@Valid @RequestBody SetReminderRequest request, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        Reminder reminder = reminderService.setReminder(
                userId,
                request.getInfoId(),
                request.getAdvanceDays(),
                request.getRemindType()
        );
        return Result.success("提醒设置成功", reminder);
    }

    @Operation(summary = "取消提醒")
    @PostMapping("/cancel/{id}")
    public Result<Void> cancelReminder(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        reminderService.cancelReminder(userId, id);
        return Result.success("提醒已取消", null);
    }

    @Operation(summary = "获取我的提醒列表")
    @GetMapping("/list")
    public Result<PageResult<Reminder>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        Page<Reminder> page = new Page<>(current, size);
        IPage<Reminder> result = reminderService.getUserReminders(page, userId);
        return Result.success(PageResult.of(result));
    }

    @Operation(summary = "获取日历提醒")
    @GetMapping("/calendar")
    public Result<List<Reminder>> calendarReminders(
            @RequestParam String startDate,
            @RequestParam String endDate,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        List<Reminder> reminders = reminderService.getCalendarReminders(userId, startDate, endDate);
        return Result.success(reminders);
    }

    @Data
    public static class SetReminderRequest {
        @NotNull(message = "信息ID不能为空")
        private Long infoId;

        @NotNull(message = "提前天数不能为空")
        private Integer advanceDays;

        private String remindType = "site"; // site/email/wechat
    }
}
