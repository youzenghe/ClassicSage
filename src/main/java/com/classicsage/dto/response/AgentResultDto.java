package com.classicsage.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 单个 Agent 输出
 *
 * @author classicsage
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentResultDto implements Serializable {
    /** Agent 编码 */
    private String agent;
    /** Agent 中文名 */
    private String name;
    /** Agent 图标 */
    private String icon;
    /** Agent 描述 */
    private String description;
    /** 输出文本 */
    private String result;
    /** 耗时毫秒 */
    private Long elapsedMs;
}
