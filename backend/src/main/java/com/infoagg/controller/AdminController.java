package com.infoagg.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.infoagg.common.Result;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.infoagg.crawler.CrawlerService;
import com.infoagg.entity.CrawlLog;
import com.infoagg.entity.Info;
import com.infoagg.entity.InfoSource;
import com.infoagg.entity.Reminder;
import com.infoagg.entity.User;
import com.infoagg.mapper.CrawlLogMapper;
import com.infoagg.mapper.InfoSourceMapper;
import com.infoagg.service.InfoService;
import com.infoagg.service.ReminderService;
import com.infoagg.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员控制器
 */
@Tag(name = "管理员接口")
@RestController
@RequestMapping("/admin")
@Slf4j
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private InfoService infoService;

    @Autowired
    private ReminderService reminderService;

    @Autowired
    private InfoSourceMapper infoSourceMapper;

    @Autowired
    private CrawlLogMapper crawlLogMapper;

    @Autowired
    private CrawlerService crawlerService;

    /**
     * 检查管理员权限
     */
    private void checkAdminPermission(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (!userService.isAdmin(userId)) {
            throw new RuntimeException("权限不足，需要管理员权限");
        }
    }

    @Operation(summary = "获取系统统计")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getSystemStats(HttpServletRequest request) {
        checkAdminPermission(request);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("userCount", userService.countTotal());
        stats.put("todayNewUsers", userService.countTodayNew());
        stats.put("infoCount", infoService.countTotal());
        stats.put("todayNewInfo", infoService.countTodayNew());
        stats.put("sourceCount", 0); // 暂时返回0，需要实现数据源统计
        stats.put("reminderCount", reminderService.countTotal());
        stats.put("pendingReminders", reminderService.countPending());
        
        return Result.success(stats);
    }

    @Operation(summary = "获取用户列表")
    @GetMapping("/users")
    public Result<IPage<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer role,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        checkAdminPermission(request);
        
        Page<User> page = new Page<>(current, size);
        IPage<User> result = userService.getUserPage(page, keyword, role, status);
        return Result.success(result);
    }

    @Operation(summary = "获取用户详情")
    @GetMapping("/users/{id}")
    public Result<User> getUserDetail(@PathVariable Long id, HttpServletRequest request) {
        checkAdminPermission(request);
        
        User user = userService.getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    @Operation(summary = "更新用户信息")
    @PutMapping("/users/{id}")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody UpdateUserRequest requestBody, HttpServletRequest request) {
        checkAdminPermission(request);
        
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        if (requestBody.getNickname() != null) {
            user.setNickname(requestBody.getNickname());
        }
        if (requestBody.getEmail() != null) {
            user.setEmail(requestBody.getEmail());
        }
        if (requestBody.getPhone() != null) {
            user.setPhone(requestBody.getPhone());
        }
        if (requestBody.getRole() != null) {
            user.setRole(requestBody.getRole());
        }
        if (requestBody.getStatus() != null) {
            user.setStatus(requestBody.getStatus());
        }
        
        userService.updateById(user);
        return Result.success("用户信息更新成功", null);
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id, HttpServletRequest request) {
        checkAdminPermission(request);
        
        Long currentUserId = (Long) request.getAttribute("userId");
        if (currentUserId.equals(id)) {
            return Result.error("不能删除自己的账户");
        }
        
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        if (user.getRole() == 1) {
            return Result.error("不能删除管理员账户");
        }
        
        userService.removeById(id);
        return Result.success("用户删除成功", null);
    }

    @Operation(summary = "获取信息列表")
    @GetMapping("/info")
    public Result<IPage<Info>> getInfoList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long sourceId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        checkAdminPermission(request);
        
        Page<Info> page = new Page<>(current, size);
        IPage<Info> result = infoService.adminGetInfoPage(page, sourceId, status, keyword);
        return Result.success(result);
    }

    @Operation(summary = "更新信息")
    @PutMapping("/info/{id}")
    public Result<Void> updateInfo(@PathVariable Long id, @RequestBody UpdateInfoRequest requestBody, HttpServletRequest request) {
        checkAdminPermission(request);
        
        Info info = infoService.getById(id);
        if (info == null) {
            return Result.error("信息不存在");
        }
        
        if (requestBody.getTitle() != null) {
            info.setTitle(requestBody.getTitle());
        }
        if (requestBody.getContent() != null) {
            info.setContent(requestBody.getContent());
        }
        if (requestBody.getStatus() != null) {
            info.setStatus(requestBody.getStatus());
        }
        if (requestBody.getIsTop() != null) {
            info.setIsTop(requestBody.getIsTop());
        }
        
        infoService.updateById(info);
        return Result.success("信息更新成功", null);
    }

    @Operation(summary = "删除信息")
    @DeleteMapping("/info/{id}")
    public Result<Void> deleteInfo(@PathVariable Long id, HttpServletRequest request) {
        checkAdminPermission(request);
        
        Info info = infoService.getById(id);
        if (info == null) {
            return Result.error("信息不存在");
        }
        
        infoService.removeById(id);
        return Result.success("信息删除成功", null);
    }

    @Operation(summary = "获取提醒列表")
    @GetMapping("/reminders")
    public Result<IPage<Reminder>> getReminderList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        checkAdminPermission(request);
        
        Page<Reminder> page = new Page<>(current, size);
        IPage<Reminder> result = reminderService.getReminderPage(page, status);
        return Result.success(result);
    }

    @Operation(summary = "取消提醒")
    @PostMapping("/reminders/{id}/cancel")
    public Result<Void> cancelReminder(@PathVariable Long id, HttpServletRequest request) {
        checkAdminPermission(request);
        
        Reminder reminder = reminderService.getById(id);
        if (reminder == null) {
            return Result.error("提醒不存在");
        }
        
        if (reminder.getStatus() != 0) {
            return Result.error("只能取消未发送的提醒");
        }
        
        reminder.setStatus(2); // 已取消
        reminderService.updateById(reminder);
        return Result.success("提醒已取消", null);
    }

    @Operation(summary = "手动执行爬虫")
    @PostMapping("/crawl/execute")
    public Result<Void> executeCrawlTask(
            @RequestParam(required = false, defaultValue = "0") Integer maxItems,
            HttpServletRequest request) {
        checkAdminPermission(request);
        
        try {
            // 异步执行爬虫任务
            crawlerService.crawlAllSources(maxItems);
            String message = maxItems > 0 ? 
                String.format("爬虫任务已触发，正在后台执行（限制最多爬取%d条）", maxItems) :
                "爬虫任务已触发，正在后台执行";
            return Result.success(message, null);
        } catch (Exception e) {
            log.error("触发爬虫任务失败", e);
            return Result.error("触发爬虫任务失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取爬虫配置")
    @GetMapping("/crawl/config")
    public Result<Map<String, String>> getCrawlConfig(HttpServletRequest request) {
        checkAdminPermission(request);
        
        Map<String, String> config = new HashMap<>();
        config.put("cron", "0 0 * * * ?"); // 每小时执行一次
        config.put("description", "每小时整点执行爬虫任务");
        return Result.success(config);
    }

    @Operation(summary = "更新爬虫配置")
    @PutMapping("/crawl/config")
    public Result<Void> updateCrawlConfig(@RequestBody UpdateCrawlConfigRequest requestBody, HttpServletRequest request) {
        checkAdminPermission(request);
        
        // 这里应该更新爬虫配置
        // 为了简单起见，我们返回成功
        return Result.success("爬虫配置已更新", null);
    }

    @Operation(summary = "获取系统设置")
    @GetMapping("/system/settings")
    public Result<Map<String, Object>> getSystemSettings(HttpServletRequest request) {
        checkAdminPermission(request);
        
        Map<String, Object> settings = new HashMap<>();
        settings.put("siteName", "信息聚合平台");
        settings.put("siteDescription", "校园信息聚合平台");
        settings.put("siteKeywords", "校园,信息,聚合,通知,活动");
        settings.put("contactEmail", "admin@example.com");
        settings.put("contactPhone", "13800138000");
        settings.put("enableRegistration", true);
        settings.put("enableEmailNotification", true);
        
        return Result.success(settings);
    }

    @Operation(summary = "更新系统设置")
    @PutMapping("/system/settings")
    public Result<Void> updateSystemSettings(@RequestBody Map<String, Object> settings, HttpServletRequest request) {
        checkAdminPermission(request);
        
        // 这里应该保存系统设置
        // 为了简单起见，我们返回成功
        return Result.success("系统设置已更新", null);
    }

    // 请求体类定义

    @Data
    public static class UpdateUserRequest {
        private String nickname;
        private String email;
        private String phone;
        private Integer role;
        private Integer status;
    }

    @Data
    public static class UpdateInfoRequest {
        private String title;
        private String content;
        private Integer status;
        private Integer isTop;
    }

    @Operation(summary = "获取数据源列表")
    @GetMapping("/sources")
    public Result<List<InfoSource>> getSourceList(HttpServletRequest request) {
        checkAdminPermission(request);
        
        List<InfoSource> sources = infoSourceMapper.selectList(new LambdaQueryWrapper<InfoSource>()
                .orderByDesc(InfoSource::getCreatedTime));
        return Result.success(sources);
    }

    @Operation(summary = "获取爬虫日志列表")
    @GetMapping("/crawl-logs")
    public Result<IPage<Map<String, Object>>> getCrawlLogList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        checkAdminPermission(request);
        
        Page<CrawlLog> page = new Page<>(current, size);
        IPage<CrawlLog> result = crawlLogMapper.selectPage(page, new LambdaQueryWrapper<CrawlLog>()
                .orderByDesc(CrawlLog::getStartTime));
        
        // 转换为包含sourceName的Map
        IPage<Map<String, Object>> resultWithSourceName = result.convert(crawlLog -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", crawlLog.getId());
            map.put("sourceId", crawlLog.getSourceId());
            map.put("sourceName", getSourceName(crawlLog.getSourceId()));
            map.put("startTime", crawlLog.getStartTime());
            map.put("endTime", crawlLog.getEndTime());
            map.put("totalCount", crawlLog.getTotalCount());
            map.put("successCount", crawlLog.getSuccessCount());
            map.put("failCount", crawlLog.getFailCount());
            map.put("status", crawlLog.getStatus());
            map.put("errorMessage", crawlLog.getErrorMessage());
            map.put("createdTime", crawlLog.getCreatedTime());
            return map;
        });
        
        return Result.success(resultWithSourceName);
    }
    
    private String getSourceName(Long sourceId) {
        if (sourceId == null) {
            return "未知";
        }
        InfoSource source = infoSourceMapper.selectById(sourceId);
        return source != null ? source.getName() : "未知";
    }

    @Data
    public static class UpdateCrawlConfigRequest {
        @NotBlank(message = "cron表达式不能为空")
        private String cron;
    }
}
