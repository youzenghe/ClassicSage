package com.classicsage.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 图谱 DIY 搜索请求（书名生成）
 *
 * @author classicsage
 */
@Data
public class DiySearchRequest {
    /** 书名/作品名 */
    @NotBlank(message = "请输入书名")
    private String bookName;

    /** 模式：local / network */
    private String mode = "network";
}
