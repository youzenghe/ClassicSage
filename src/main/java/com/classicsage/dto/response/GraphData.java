package com.classicsage.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 图谱数据 - 前端 D3 力导图通用格式
 *
 * <p>结构：
 * <pre>
 * {
 *   "data":  [ {name, category}, ... ],
 *   "links": [ {source, target, value}, ... ]
 * }
 * </pre>
 *
 * @author classicsage
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GraphData implements Serializable {

    private List<Node> data = new ArrayList<>();
    private List<Link> links = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Node implements Serializable {
        /** 人物姓名 */
        private String name;
        /** 阵营序号（前端着色） */
        private Integer category;
        /** 阵营名（可选，便于阅读） */
        private String categoryName;
        /** 图片 URL（可选） */
        private String imageUrl;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Link implements Serializable {
        /** 源节点下标（在 data 数组中） */
        private Integer source;
        /** 目标节点下标 */
        private Integer target;
        /** 关系文本 */
        private String value;
    }
}
