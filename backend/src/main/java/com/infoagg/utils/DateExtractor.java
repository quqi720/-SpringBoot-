package com.infoagg.utils;

import com.hankcs.hanlp.HanLP;
import com.hankcs.hanlp.seg.common.Term;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 截止日期提取工具
 * 使用HanLP进行NLP时间词识别，结合正则表达式提取截止日期
 */
@Slf4j
@Component
public class DateExtractor {

    // 截止关键词
    private static final String[] DEADLINE_KEYWORDS = {
            "截止", "截至", "报名截止", "提交截止", "申请截止", "报名时间",
            "截止日期", "截止时间", "报名截止日期", "最后期限", "deadline"
    };

    // 常见日期格式正则
    private static final Pattern[] DATE_PATTERNS = {
            // 2025年4月10日
            Pattern.compile("(\\d{4})年(\\d{1,2})月(\\d{1,2})日?"),
            // 2025-04-10 或 2025/04/10
            Pattern.compile("(\\d{4})[-/](\\d{1,2})[-/](\\d{1,2})"),
            // 2025.4.10
            Pattern.compile("(\\d{4})\\.(\\d{1,2})\\.(\\d{1,2})"),
            // 4月10日（当年）
            Pattern.compile("(\\d{1,2})月(\\d{1,2})日?"),
    };

    /**
     * 从文本中提取截止日期
     */
    public LocalDateTime extractDeadline(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }

        // 1. 首先尝试在截止关键词附近查找日期
        LocalDateTime deadline = extractDateNearKeyword(text);
        if (deadline != null) {
            return deadline;
        }

        // 2. 使用HanLP提取时间词
        deadline = extractDateByHanLP(text);
        if (deadline != null) {
            return deadline;
        }

        // 3. 直接用正则提取第一个日期（兜底方案）
        return extractFirstDate(text);
    }

    /**
     * 在截止关键词附近查找日期
     */
    private LocalDateTime extractDateNearKeyword(String text) {
        for (String keyword : DEADLINE_KEYWORDS) {
            int index = text.indexOf(keyword);
            if (index != -1) {
                // 取关键词后100个字符范围内查找日期
                int endIndex = Math.min(index + keyword.length() + 100, text.length());
                String searchArea = text.substring(index, endIndex);
                
                LocalDateTime date = extractFirstDate(searchArea);
                if (date != null) {
                    return date;
                }
            }
        }
        return null;
    }

    /**
     * 使用HanLP提取时间词
     */
    private LocalDateTime extractDateByHanLP(String text) {
        try {
            List<Term> terms = HanLP.segment(text);
            List<String> timeWords = new ArrayList<>();

            // 收集时间词（词性为t）
            StringBuilder timeBuilder = new StringBuilder();
            for (Term term : terms) {
                if (term.nature.toString().startsWith("t") || term.nature.toString().equals("m")) {
                    timeBuilder.append(term.word);
                } else if (timeBuilder.length() > 0) {
                    timeWords.add(timeBuilder.toString());
                    timeBuilder = new StringBuilder();
                }
            }
            if (timeBuilder.length() > 0) {
                timeWords.add(timeBuilder.toString());
            }

            // 尝试解析时间词
            for (String timeWord : timeWords) {
                LocalDateTime date = parseDate(timeWord);
                if (date != null) {
                    return date;
                }
            }
        } catch (Exception e) {
            log.warn("HanLP提取时间词失败: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 提取文本中的第一个日期
     */
    private LocalDateTime extractFirstDate(String text) {
        for (Pattern pattern : DATE_PATTERNS) {
            Matcher matcher = pattern.matcher(text);
            if (matcher.find()) {
                try {
                    int year, month, day;
                    
                    if (matcher.groupCount() == 3) {
                        year = Integer.parseInt(matcher.group(1));
                        month = Integer.parseInt(matcher.group(2));
                        day = Integer.parseInt(matcher.group(3));
                    } else if (matcher.groupCount() == 2) {
                        // 只有月日，使用当年
                        year = LocalDate.now().getYear();
                        month = Integer.parseInt(matcher.group(1));
                        day = Integer.parseInt(matcher.group(2));
                        // 如果日期已过，使用下一年
                        LocalDate date = LocalDate.of(year, month, day);
                        if (date.isBefore(LocalDate.now())) {
                            year++;
                        }
                    } else {
                        continue;
                    }

                    // 验证日期有效性
                    if (month >= 1 && month <= 12 && day >= 1 && day <= 31) {
                        return LocalDateTime.of(year, month, day, 23, 59, 59);
                    }
                } catch (Exception e) {
                    log.debug("日期解析失败: {}", e.getMessage());
                }
            }
        }
        return null;
    }

    /**
     * 解析日期字符串
     */
    private LocalDateTime parseDate(String dateStr) {
        // 尝试多种格式
        String[] formats = {
                "yyyy年M月d日",
                "yyyy年MM月dd日",
                "yyyy-M-d",
                "yyyy-MM-dd",
                "yyyy/M/d",
                "yyyy/MM/dd",
                "yyyy.M.d",
                "yyyy.MM.dd"
        };

        for (String format : formats) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
                LocalDate date = LocalDate.parse(dateStr, formatter);
                return date.atTime(23, 59, 59);
            } catch (DateTimeParseException ignored) {
            }
        }

        // 尝试用正则提取
        return extractFirstDate(dateStr);
    }

    /**
     * 格式化截止日期为字符串
     */
    public String formatDeadline(LocalDateTime deadline) {
        if (deadline == null) {
            return null;
        }
        return deadline.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }
}
