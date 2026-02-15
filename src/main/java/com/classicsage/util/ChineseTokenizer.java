package com.classicsage.util;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 中文分词工具（基于字符 bigram + 关键词）
 *
 * <p>替代原 Python 的 pyltp 分词，采用轻量级实现：
 * <ol>
 *     <li>按标点切分成短语</li>
 *     <li>每个短语保留整体作为 token</li>
 *     <li>同时生成字符 bigram 增强召回</li>
 * </ol>
 *
 * @author classicsage
 */
@Component
public class ChineseTokenizer {

    private static final Pattern PUNCTUATION = Pattern.compile("[，。！？；：\"'\"\"''「」【】、,.!?;:\\s]+");

    /**
     * 分词
     */
    public List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return tokens;
        }

        // 1. 按标点切分
        String cleaned = PUNCTUATION.matcher(text).replaceAll(" ");
        String[] words = cleaned.trim().split("\\s+");

        // 2. 每个词组保留整体 + 生成字符 bigram
        for (String w : words) {
            if (w.isEmpty()) {
                continue;
            }
            tokens.add(w);
            // 生成字符 bigram
            for (int i = 0; i < w.length() - 1; i++) {
                tokens.add(w.substring(i, i + 2));
            }
        }
        return tokens;
    }
}
