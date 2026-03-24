package com.infoagg.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.infoagg.entity.Info;
import com.infoagg.entity.Notification;
import com.infoagg.entity.Reminder;
import com.infoagg.entity.User;
import com.infoagg.exception.BusinessException;
import com.infoagg.mapper.InfoMapper;
import com.infoagg.mapper.NotificationMapper;
import com.infoagg.mapper.ReminderMapper;
import com.infoagg.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 提醒服务
 */
@Slf4j
@Service
public class ReminderService extends ServiceImpl<ReminderMapper, Reminder> {

    @Autowired
    private InfoMapper infoMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NotificationMapper notificationMapper;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    /**
     * 设置提醒
     */
    public Reminder setReminder(Long userId, Long infoId, Integer advanceDays, String remindType) {
        // 检查信息是否存在
        Info info = infoMapper.selectById(infoId);
        if (info == null) {
            throw BusinessException.notFound("信息不存在");
        }

        // 检查信息是否有截止日期
        if (info.getDeadline() == null) {
            throw BusinessException.of("该信息没有截止日期，无法设置提醒");
        }

        // 检查是否已设置提醒
        Reminder existReminder = baseMapper.selectByUserAndInfo(userId, infoId);
        if (existReminder != null && existReminder.getStatus() == 0) {
            throw BusinessException.of("您已设置过该信息的提醒");
        }

        // 计算提醒时间
        LocalDateTime remindTime = info.getDeadline().minusDays(advanceDays);
        if (remindTime.isBefore(LocalDateTime.now())) {
            throw BusinessException.of("提醒时间已过，请调整提前天数");
        }

        // 如果存在已取消的提醒，则更新它
        if (existReminder != null && existReminder.getStatus() == 2) {
            existReminder.setRemindTime(remindTime);
            existReminder.setAdvanceDays(advanceDays);
            existReminder.setRemindType(remindType != null ? remindType : "site");
            existReminder.setStatus(0); // 重新激活
            existReminder.setUpdatedTime(LocalDateTime.now());
            updateById(existReminder);
            return existReminder;
        }

        // 创建新提醒
        Reminder reminder = new Reminder();
        reminder.setUserId(userId);
        reminder.setInfoId(infoId);
        reminder.setRemindTime(remindTime);
        reminder.setAdvanceDays(advanceDays);
        reminder.setRemindType(remindType != null ? remindType : "site");
        reminder.setStatus(0); // 未发送

        save(reminder);
        return reminder;
    }

    /**
     * 取消提醒
     */
    public void cancelReminder(Long userId, Long reminderId) {
        Reminder reminder = getById(reminderId);
        if (reminder == null || !reminder.getUserId().equals(userId)) {
            throw BusinessException.notFound("提醒不存在");
        }

        reminder.setStatus(2); // 已取消
        updateById(reminder);
    }

    /**
     * 获取用户提醒列表
     */
    public IPage<Reminder> getUserReminders(Page<Reminder> page, Long userId) {
        return baseMapper.selectByUserIdWithInfo(page, userId);
    }

    /**
     * 获取日历提醒
     */
    public List<Reminder> getCalendarReminders(Long userId, String startDate, String endDate) {
        return baseMapper.selectCalendarReminders(userId, startDate, endDate);
    }

    /**
     * 处理待发送的提醒
     */
    public void processPendingReminders() {
        LocalDateTime now = LocalDateTime.now();
        List<Reminder> pendingReminders = baseMapper.selectPendingReminders(now);

        for (Reminder reminder : pendingReminders) {
            try {
                sendReminder(reminder);
                reminder.setStatus(1); // 已发送
                reminder.setSentTime(LocalDateTime.now());
                updateById(reminder);
            } catch (Exception e) {
                log.error("发送提醒失败: reminderId={}", reminder.getId(), e);
            }
        }
    }

    /**
     * 发送提醒
     */
    @Async
    public void sendReminder(Reminder reminder) {
        Info info = infoMapper.selectById(reminder.getInfoId());
        User user = userMapper.selectById(reminder.getUserId());

        if (info == null || user == null) {
            return;
        }

        String title = "截止日期提醒: " + info.getTitle();
        String content = String.format("您关注的「%s」将于 %s 截止，请及时处理！\n原文链接：%s",
                info.getTitle(),
                info.getDeadline().toLocalDate().toString(),
                info.getUrl());

        String remindType = reminder.getRemindType();

        // 站内信
        if (remindType.contains("site")) {
            sendSiteNotification(user.getId(), title, content, reminder.getInfoId());
        }

        // 邮件
        if (remindType.contains("email") && user.getEmail() != null) {
            sendEmailNotification(user.getEmail(), title, content);
        }

        // 微信（如果已绑定）
        if (remindType.contains("wechat") && user.getWechatOpenid() != null) {
            sendWechatNotification(user.getWechatOpenid(), title, content);
        }
    }

    /**
     * 发送站内消息
     */
    private void sendSiteNotification(Long userId, String title, String content, Long relatedId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType("reminder");
        notification.setRelatedId(relatedId);
        notification.setIsRead(0);
        notificationMapper.insert(notification);
    }

    /**
     * 发送邮件通知
     */
    private void sendEmailNotification(String email, String title, String content) {
        if (mailSender == null) {
            log.warn("邮件服务未配置");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject(title);
            message.setText(content);
            mailSender.send(message);
            log.info("邮件发送成功: {}", email);
        } catch (Exception e) {
            log.error("邮件发送失败: {}", email, e);
        }
    }

    /**
     * 发送微信通知（调用微信测试号接口）
     */
    private void sendWechatNotification(String openId, String title, String content) {
        // TODO: 实现微信测试号模板消息发送
        log.info("微信通知发送: openId={}, title={}", openId, title);
    }

    /**
     * 统计今日待提醒数量
     */
    public long countTodayPending() {
        LocalDate today = LocalDate.now();
        return count(new LambdaQueryWrapper<Reminder>()
                .eq(Reminder::getStatus, 0)
                .between(Reminder::getRemindTime, today.atStartOfDay(), today.plusDays(1).atStartOfDay()));
    }

    /**
     * 分页查询提醒列表（管理员）
     */
    public IPage<Reminder> getReminderPage(Page<Reminder> page, Integer status) {
        LambdaQueryWrapper<Reminder> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Reminder::getStatus, status);
        }
        wrapper.orderByDesc(Reminder::getCreatedTime);
        return page(page, wrapper);
    }

    /**
     * 统计提醒总数
     */
    public long countTotal() {
        return count();
    }

    /**
     * 统计待处理提醒数量
     */
    public long countPending() {
        return count(new LambdaQueryWrapper<Reminder>().eq(Reminder::getStatus, 0));
    }
}
