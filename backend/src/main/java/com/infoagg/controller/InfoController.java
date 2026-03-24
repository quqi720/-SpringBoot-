package com.infoagg.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.infoagg.common.PageResult;
import com.infoagg.common.Result;
import com.infoagg.entity.Info;
import com.infoagg.service.InfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 信息控制器
 */
@Tag(name = "信息接口")
@RestController
@RequestMapping("/info")
public class InfoController {

    @Autowired
    private InfoService infoService;

    @Operation(summary = "获取信息列表")
    @GetMapping("/list")
    public Result<PageResult<Info>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long sourceId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        Page<Info> page = new Page<>(current, size);
        IPage<Info> result = infoService.getInfoPage(page, sourceId, category, tag, keyword, startTime, endTime, userId);
        return Result.success(PageResult.of(result));
    }

    @Operation(summary = "获取订阅信息列表")
    @GetMapping("/subscribed")
    public Result<PageResult<Info>> subscribedList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String tag,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        Page<Info> page = new Page<>(current, size);
        IPage<Info> result = infoService.getSubscribedInfoPage(page, userId, category, tag);
        return Result.success(PageResult.of(result));
    }

    @Operation(summary = "获取信息详情")
    @GetMapping("/detail/{id}")
    public Result<Info> detail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Info info = infoService.getInfoDetail(id, userId);
        return Result.success(info);
    }

    @Operation(summary = "搜索信息")
    @GetMapping("/search")
    public Result<PageResult<Info>> search(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam String keyword) {

        Page<Info> page = new Page<>(current, size);
        IPage<Info> result = infoService.search(page, keyword);
        return Result.success(PageResult.of(result));
    }

    @Operation(summary = "获取推荐信息")
    @GetMapping("/recommend")
    public Result<List<Info>> recommend(
            @RequestParam Long infoId,
            @RequestParam(defaultValue = "5") Integer limit) {

        Info info = infoService.getById(infoId);
        if (info == null || info.getTags() == null) {
            return Result.success(Collections.emptyList());
        }
        List<Info> result = infoService.getRecommendByTags(info.getTags(), infoId, limit);
        return Result.success(result);
    }

    @Operation(summary = "切换收藏状态")
    @PostMapping("/{id}/favorite")
    public Result<String> toggleFavorite(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean isFavorited = infoService.toggleFavorite(userId, id);
        String message = isFavorited ? "收藏成功" : "取消收藏成功";
        return Result.success(message);
    }

    @Operation(summary = "获取用户收藏列表")
    @GetMapping("/favorites")
    public Result<PageResult<Info>> getFavorites(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        Page<Info> page = new Page<>(current, size);
        IPage<Info> result = infoService.getUserFavorites(page, userId);
        return Result.success(PageResult.of(result));
    }

    @Operation(summary = "获取热门标签")
    @GetMapping("/hot-tags")
    public Result<List<Object>> getHotTags() {
        // 暂时返回示例数据
        List<Object> tags = new ArrayList<>();
        tags.add(Collections.singletonMap("name", "竞赛"));
        tags.add(Collections.singletonMap("name", "招聘"));
        tags.add(Collections.singletonMap("name", "实习"));
        tags.add(Collections.singletonMap("name", "通知"));
        tags.add(Collections.singletonMap("name", "讲座"));
        return Result.success(tags);
    }

    @Operation(summary = "获取推荐信息列表（无参数）")
    @GetMapping("/recommend-list")
    public Result<List<Info>> getRecommendList(@RequestParam(defaultValue = "5") Integer limit, HttpServletRequest request) {
        // 暂时返回最新的5条信息作为推荐
        Long userId = (Long) request.getAttribute("userId");
        Page<Info> page = new Page<>(1, limit);
        IPage<Info> result = infoService.getInfoPage(page, null, null, null, null, null, null, userId);
        return Result.success(result.getRecords());
    }
}
