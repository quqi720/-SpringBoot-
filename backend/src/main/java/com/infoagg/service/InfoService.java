package com.infoagg.service;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.infoagg.entity.Info;
import com.infoagg.entity.UserFavorite;
import com.infoagg.entity.Reminder;
import com.infoagg.exception.BusinessException;
import com.infoagg.mapper.InfoMapper;
import com.infoagg.mapper.UserFavoriteMapper;
import com.infoagg.mapper.ReminderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 信息服务
 */
@Slf4j
@Service
public class InfoService extends ServiceImpl<InfoMapper, Info> {

    @Autowired
    private UserFavoriteMapper userFavoriteMapper;

    @Autowired
    private ReminderMapper reminderMapper;

    /**
     * 分页查询信息列表
     */
    public IPage<Info> getInfoPage(Page<Info> page, Long sourceId, String category, 
                                    String tag, String keyword, String startTime, String endTime, Long userId) {
        IPage<Info> result = baseMapper.selectInfoPage(page, sourceId, category, tag, keyword, startTime, endTime);
        // 设置收藏和提醒状态
        setFavoriteAndReminderStatus(result.getRecords(), userId);
        return result;
    }

    /**
     * 查询用户订阅的信息列表
     */
    public IPage<Info> getSubscribedInfoPage(Page<Info> page, Long userId, String category, String tag) {
        return baseMapper.selectSubscribedInfoPage(page, userId, category, tag);
    }

    /**
     * 获取信息详情
     */
    public Info getInfoDetail(Long id, Long userId) {
        Info info = getById(id);
        if (info == null || info.getStatus() != 1) {
            throw BusinessException.notFound("信息不存在");
        }

        // 增加浏览量
        baseMapper.incrementViewCount(id);
        info.setViewCount(info.getViewCount() + 1);

        // 查询是否已收藏
        if (userId != null) {
            UserFavorite favorite = userFavoriteMapper.selectByUserAndInfo(userId, id);
            info.setIsFavorited(favorite != null);

            Reminder reminder = reminderMapper.selectByUserAndInfo(userId, id);
            // 只有状态为0（未发送）的提醒才视为有效提醒
            info.setHasReminder(reminder != null && reminder.getStatus() == 0);
            if (reminder != null && reminder.getStatus() == 0) {
                info.setReminderId(reminder.getId());
            }
        }

        return info;
    }

    /**
     * 全文搜索
     */
    public IPage<Info> search(Page<Info> page, String keyword) {
        if (!StringUtils.hasText(keyword)) {
            throw BusinessException.of("搜索关键词不能为空");
        }
        return baseMapper.fullTextSearch(page, keyword);
    }

    /**
     * 推荐相似信息
     */
    public List<Info> getRecommendByTags(List<String> tags, Long excludeId, Integer limit) {
        return baseMapper.selectRecommendByTags(tags, excludeId, limit != null ? limit : 5);
    }

    /**
     * 保存爬取的信息
     */
    public Info saveOrUpdateInfo(Info info) {
        // 生成URL哈希用于去重
        String urlHash = DigestUtil.md5Hex(info.getUrl());
        info.setUrlHash(urlHash);

        // 检查是否已存在
        Info existInfo = baseMapper.selectByUrlHash(urlHash);
        if (existInfo != null) {
            // 更新已存在的信息
            info.setId(existInfo.getId());
            updateById(info);
            return info;
        }

        // 生成摘要
        if (!StringUtils.hasText(info.getSummary()) && StringUtils.hasText(info.getContent())) {
            String content = info.getContent().replaceAll("<[^>]+>", ""); // 去除HTML标签
            info.setSummary(content.length() > 200 ? content.substring(0, 200) + "..." : content);
        }

        // 设置默认值
        if (info.getViewCount() == null) {
            info.setViewCount(0);
        }
        if (info.getFavoriteCount() == null) {
            info.setFavoriteCount(0);
        }
        if (info.getIsTop() == null) {
            info.setIsTop(0);
        }
        if (info.getStatus() == null) {
            info.setStatus(1);
        }
        if (info.getCrawlTime() == null) {
            info.setCrawlTime(LocalDateTime.now());
        }

        save(info);
        return info;
    }

    /**
     * 检查URL是否已存在
     */
    public boolean existsByUrl(String url) {
        String urlHash = DigestUtil.md5Hex(url);
        return baseMapper.selectByUrlHash(urlHash) != null;
    }

    /**
     * 管理员编辑信息
     */
    public Info adminUpdateInfo(Long id, String title, String content, LocalDateTime deadline, 
                                List<String> tags, Integer isTop, Integer status) {
        Info info = getById(id);
        if (info == null) {
            throw BusinessException.notFound("信息不存在");
        }

        if (StringUtils.hasText(title)) {
            info.setTitle(title);
        }
        if (StringUtils.hasText(content)) {
            info.setContent(content);
            // 重新生成摘要
            String plainContent = content.replaceAll("<[^>]+>", "");
            info.setSummary(plainContent.length() > 200 ? plainContent.substring(0, 200) + "..." : plainContent);
        }
        if (deadline != null) {
            info.setDeadline(deadline);
        }
        if (tags != null) {
            info.setTags(tags);
        }
        if (isTop != null) {
            info.setIsTop(isTop);
        }
        if (status != null) {
            info.setStatus(status);
        }

        updateById(info);
        return info;
    }

    /**
     * 管理员分页查询
     */
    public IPage<Info> adminGetInfoPage(Page<Info> page, Long sourceId, Integer status, String keyword) {
        LambdaQueryWrapper<Info> wrapper = new LambdaQueryWrapper<>();
        if (sourceId != null) {
            wrapper.eq(Info::getSourceId, sourceId);
        }
        if (status != null) {
            wrapper.eq(Info::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Info::getTitle, keyword).or().like(Info::getContent, keyword));
        }
        wrapper.orderByDesc(Info::getCreatedTime);
        return page(page, wrapper);
    }

    /**
     * 统计信息总数
     */
    public long countTotal() {
        return count(new LambdaQueryWrapper<Info>().eq(Info::getStatus, 1));
    }

    /**
     * 统计今日新增信息
     */
    public long countTodayNew() {
        LocalDateTime today = LocalDateTime.now().toLocalDate().atStartOfDay();
        return count(new LambdaQueryWrapper<Info>()
                .eq(Info::getStatus, 1)
                .ge(Info::getCrawlTime, today));
    }

    /**
     * 按信息源统计信息数量
     */
    public long countBySourceId(Long sourceId) {
        return count(new LambdaQueryWrapper<Info>()
                .eq(Info::getSourceId, sourceId)
                .eq(Info::getStatus, 1));
    }

    /**
     * 切换收藏状态
     */
    public boolean toggleFavorite(Long userId, Long infoId) {
        UserFavorite favorite = userFavoriteMapper.selectByUserAndInfo(userId, infoId);
        if (favorite != null) {
            // 取消收藏
            userFavoriteMapper.deleteById(favorite.getId());
            // 更新信息收藏数
            Info info = getById(infoId);
            if (info != null) {
                info.setFavoriteCount(info.getFavoriteCount() - 1);
                updateById(info);
            }
            return false;
        } else {
            // 添加收藏
            favorite = new UserFavorite();
            favorite.setUserId(userId);
            favorite.setInfoId(infoId);
            favorite.setCreatedTime(LocalDateTime.now());
            userFavoriteMapper.insert(favorite);
            // 更新信息收藏数
            Info info = getById(infoId);
            if (info != null) {
                info.setFavoriteCount(info.getFavoriteCount() + 1);
                updateById(info);
            }
            return true;
        }
    }

    /**
     * 设置收藏和提醒状态
     */
    private void setFavoriteAndReminderStatus(List<Info> infos, Long userId) {
        if (infos == null || infos.isEmpty() || userId == null) {
            return;
        }
        
        for (Info info : infos) {
            // 查询是否已收藏
            UserFavorite favorite = userFavoriteMapper.selectByUserAndInfo(userId, info.getId());
            info.setIsFavorited(favorite != null);
            
            // 查询是否已设置提醒
            Reminder reminder = reminderMapper.selectByUserAndInfo(userId, info.getId());
            // 只有状态为0（未发送）的提醒才视为有效提醒
            info.setHasReminder(reminder != null && reminder.getStatus() == 0);
            if (reminder != null && reminder.getStatus() == 0) {
                info.setReminderId(reminder.getId());
            }
        }
    }

    /**
     * 获取用户收藏列表
     */
    public IPage<Info> getUserFavorites(Page<Info> page, Long userId) {
        return baseMapper.selectUserFavorites(page, userId);
    }
}
