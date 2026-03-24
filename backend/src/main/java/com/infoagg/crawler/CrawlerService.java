package com.infoagg.crawler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.infoagg.entity.CrawlLog;
import com.infoagg.entity.Info;
import com.infoagg.entity.InfoSource;
import com.infoagg.entity.Tag;
import com.infoagg.mapper.CrawlLogMapper;
import com.infoagg.mapper.InfoSourceMapper;
import com.infoagg.mapper.TagMapper;
import com.infoagg.service.InfoService;
import com.infoagg.utils.DateExtractor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 爬虫服务
 */
@Slf4j
@Service
public class CrawlerService {

    @Autowired
    private InfoSourceMapper infoSourceMapper;

    @Autowired
    private InfoService infoService;

    @Autowired
    private CrawlLogMapper crawlLogMapper;

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private DateExtractor dateExtractor;

    @Value("${crawler.user-agent}")
    private String userAgent;

    @Value("${crawler.connection-timeout}")
    private int connectionTimeout;

    @Value("${crawler.read-timeout}")
    private int readTimeout;

    /**
     * 抓取单个信息源
     */
    @Async
    public void crawlSource(Long sourceId) {
        crawlSource(sourceId, 0); // 默认不限制
    }
    
    /**
     * 抓取单个信息源（带限制）
     */
    @Async
    public void crawlSource(Long sourceId, int maxItems) {
        InfoSource source = infoSourceMapper.selectById(sourceId);
        if (source == null || source.getStatus() != 1) {
            log.warn("信息源不存在或已禁用: {}", sourceId);
            return;
        }

        // 创建爬虫日志 - 立即创建，显示"进行中"状态
        CrawlLog crawlLog = new CrawlLog();
        crawlLog.setSourceId(sourceId);
        crawlLog.setStartTime(LocalDateTime.now());
        crawlLog.setStatus(0); // 进行中
        crawlLog.setTotalCount(0);
        crawlLog.setSuccessCount(0);
        crawlLog.setFailCount(0);
        crawlLog.setErrorMessage("正在爬取中...");
        crawlLogMapper.insert(crawlLog);
        
        Long crawlLogId = crawlLog.getId();
        log.info("创建爬虫日志[{}] - 信息源[{}]开始爬取", crawlLogId, source.getName());

        int totalCount = 0;
        int successCount = 0;
        int failCount = 0;
        String errorMessage = null;

        try {
            // 获取网页内容
            Document doc = Jsoup.connect(source.getUrl())
                    .userAgent(userAgent)
                    .timeout(connectionTimeout)
                    .get();

            // 获取列表项
            Elements items = doc.select(source.getListSelector());
            totalCount = items.size();
            log.info("信息源[{}]抓取到{}条数据", source.getName(), totalCount);
            
            // 立即更新爬虫日志，显示找到的项目数量
            crawlLog.setTotalCount(totalCount);
            crawlLog.setErrorMessage("正在解析数据...");
            crawlLogMapper.updateById(crawlLog);

            int processedCount = 0;
            for (Element item : items) {
                // 如果设置了最大限制并且已经处理了足够多的项目，则停止
                if (maxItems > 0 && processedCount >= maxItems) {
                    log.info("已达到最大爬取限制{}条，停止处理", maxItems);
                    break;
                }
                
                try {
                    Info info = parseSimpleInfoItem(item, source);
                    if (info != null && !infoService.existsByUrl(info.getUrl())) {
                        // 简化处理：不需要获取详情页内容
                        // 自动分类打标签
                        List<String> tags = autoClassify(info, source);
                        info.setTags(tags);

                        infoService.saveOrUpdateInfo(info);
                        successCount++;
                        
                        // 每成功保存一条信息，更新一次爬虫日志
                        if (successCount % 5 == 0) {
                            crawlLog.setSuccessCount(successCount);
                            crawlLog.setFailCount(failCount);
                            crawlLog.setErrorMessage(String.format("已处理%d条，成功%d条，失败%d条", 
                                processedCount + 1, successCount, failCount));
                            crawlLogMapper.updateById(crawlLog);
                        }
                    }
                } catch (Exception e) {
                    log.warn("解析信息项失败: {}", e.getMessage());
                    failCount++;
                }
                
                processedCount++;
            }

            // 更新信息源最后抓取时间
            infoSourceMapper.updateLastCrawlTime(sourceId, LocalDateTime.now());

        } catch (Exception e) {
            log.error("抓取信息源失败: sourceId={}", sourceId, e);
            errorMessage = e.getMessage();
            crawlLog.setStatus(2); // 失败
        }

        // 更新爬虫日志 - 最终状态
        crawlLog.setEndTime(LocalDateTime.now());
        crawlLog.setSuccessCount(successCount);
        crawlLog.setFailCount(failCount);
        if (errorMessage != null) {
            crawlLog.setErrorMessage(errorMessage);
        } else {
            crawlLog.setErrorMessage(String.format("爬取完成：成功%d条，失败%d条", successCount, failCount));
        }
        if (crawlLog.getStatus() != 2) {
            crawlLog.setStatus(1); // 成功
        }
        crawlLogMapper.updateById(crawlLog);

        log.info("信息源[{}]抓取完成: 总数={}, 成功={}, 失败={}, 限制={}", 
                source.getName(), totalCount, successCount, failCount, maxItems > 0 ? maxItems : "无限制");
    }

    /**
     * 解析单条信息
     */
    private Info parseInfoItem(Element item, InfoSource source) {
        try {
            Info info = new Info();
            info.setSourceId(source.getId());

            // 解析标题
            Element titleElement = item.selectFirst(source.getTitleSelector());
            if (titleElement != null) {
                info.setTitle(titleElement.text().trim());
            }

            // 解析链接
            Element linkElement = item.selectFirst(source.getLinkSelector());
            if (linkElement != null) {
                String href = linkElement.attr("abs:href");
                if (href.isEmpty()) {
                    href = linkElement.attr("href");
                    // 处理相对路径
                    if (!href.startsWith("http")) {
                        href = source.getUrl() + (href.startsWith("/") ? "" : "/") + href;
                    }
                }
                info.setUrl(href);
            }

            // 解析时间
            if (source.getTimeSelector() != null) {
                Element timeElement = item.selectFirst(source.getTimeSelector());
                if (timeElement != null) {
                    LocalDateTime publishTime = dateExtractor.extractDeadline(timeElement.text());
                    info.setPublishTime(publishTime);
                }
            }

            // 如果没有标题或链接，返回null
            if (info.getTitle() == null || info.getUrl() == null) {
                return null;
            }

            // 尝试获取详情页内容
            try {
                if (source.getContentSelector() != null) {
                    Document detailDoc = Jsoup.connect(info.getUrl())
                            .userAgent(userAgent)
                            .timeout(readTimeout)
                            .get();
                    Element contentElement = detailDoc.selectFirst(source.getContentSelector());
                    if (contentElement != null) {
                        info.setContent(contentElement.html());
                    }
                }
            } catch (Exception e) {
                log.debug("获取详情页失败: {}", e.getMessage());
            }

            return info;
        } catch (Exception e) {
            log.warn("解析信息项异常: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 解析单条信息（简化版）- 只爬取基本信息，不需要详情页内容
     */
    private Info parseSimpleInfoItem(Element item, InfoSource source) {
        try {
            Info info = new Info();
            info.setSourceId(source.getId());

            // 解析标题
            Element titleElement = item.selectFirst(source.getTitleSelector());
            if (titleElement != null) {
                info.setTitle(titleElement.text().trim());
            }

            // 解析链接
            Element linkElement = item.selectFirst(source.getLinkSelector());
            if (linkElement != null) {
                String href = linkElement.attr("abs:href");
                if (href.isEmpty()) {
                    href = linkElement.attr("href");
                    // 处理相对路径
                    if (!href.startsWith("http")) {
                        href = source.getUrl() + (href.startsWith("/") ? "" : "/") + href;
                    }
                }
                info.setUrl(href);
            }

            // 解析时间
            if (source.getTimeSelector() != null) {
                Element timeElement = item.selectFirst(source.getTimeSelector());
                if (timeElement != null) {
                    LocalDateTime publishTime = dateExtractor.extractDeadline(timeElement.text());
                    info.setPublishTime(publishTime);
                }
            }

            // 如果没有标题或链接，返回null
            if (info.getTitle() == null || info.getUrl() == null) {
                return null;
            }

            // 简化处理：不需要获取详情页内容
            // 只设置一个简单的内容，使用标题作为内容
            info.setContent(info.getTitle());
            
            // 设置默认的发布时间为当前时间
            if (info.getPublishTime() == null) {
                info.setPublishTime(LocalDateTime.now());
            }

            return info;
        } catch (Exception e) {
            log.warn("解析信息项异常: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 自动分类打标签
     */
    private List<String> autoClassify(Info info, InfoSource source) {
        List<String> tags = new ArrayList<>();

        // 1. 根据信息源分类添加标签
        String category = source.getCategory();
        if ("competition".equals(category)) {
            tags.add("竞赛");
        } else if ("recruitment".equals(category)) {
            tags.add("招聘");
        } else if ("notice".equals(category)) {
            tags.add("通知");
        }

        // 2. 根据关键词匹配添加标签
        String text = info.getTitle() + " " + (info.getContent() != null ? info.getContent() : "");
        text = text.toLowerCase();

        List<Tag> allTags = tagMapper.selectList(new LambdaQueryWrapper<>());
        for (Tag tag : allTags) {
            if (text.contains(tag.getName().toLowerCase()) && !tags.contains(tag.getName())) {
                tags.add(tag.getName());
            }
        }

        // 限制标签数量
        return tags.stream().limit(5).collect(Collectors.toList());
    }

    /**
     * 抓取所有需要更新的信息源
     */
    public void crawlAllSources() {
        crawlAllSources(0); // 默认不限制
    }
    
    /**
     * 抓取所有需要更新的信息源（带限制）
     */
    public void crawlAllSources(int maxItems) {
        LocalDateTime now = LocalDateTime.now();
        List<InfoSource> sources = infoSourceMapper.selectNeedCrawl(now);
        log.info("需要抓取的信息源数量: {}", sources.size());

        for (InfoSource source : sources) {
            crawlSource(source.getId(), maxItems);
        }
    }
}
