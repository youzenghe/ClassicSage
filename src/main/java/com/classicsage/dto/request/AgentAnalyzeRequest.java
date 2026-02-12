package com.classicsage.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Multi-Agent 分析请求
 *
 * @author classicsage
 */
@Data
public class AgentAnalyzeRequest {
    /** 用户问题 */
    @NotBlank(message = "请输入分析问题")
    private String question;

    /** 书籍编码或 DIY uuid */
    private String ownerKey;
}
