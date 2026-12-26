package com.campus.errand.util;

import cn.hutool.core.util.StrUtil;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * 简易敏感词过滤：真实项目可替换为词库或第三方内容安全接口
 */
@Component
public class SensitiveUtil {

    private static final List<String> WORDS = Arrays.asList(
            "代考", "代写论文", "刷单", "博彩", "赌博", "贷款", "枪支", "违禁药品");

    public boolean contains(String text) {
        if (StrUtil.isBlank(text)) {
            return false;
        }
        return WORDS.stream().anyMatch(text::contains);
    }

    public String filter(String text) {
        if (StrUtil.isBlank(text)) {
            return text;
        }
        String result = text;
        for (String w : WORDS) {
            result = result.replace(w, "**");
        }
        return result;
    }
}
