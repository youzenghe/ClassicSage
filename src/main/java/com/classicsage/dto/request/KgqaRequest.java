package com.classicsage.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * KGQA 问答请求
 *
 * @author classicsage
 */
@Data
public class KgqaRequest {
    /** 自然语言问题 */
    @NotBlank(message = "问题不能为空")
    @Size(max = 500, message = "问题长度不能超过 500 字")
    private String question;

    /** 书籍编码（可选，DIY 场景使用 uuid） */
    private String bookCode;

    /** DIY 图谱 UUID（可选） */
    private String diyUuid;
}
