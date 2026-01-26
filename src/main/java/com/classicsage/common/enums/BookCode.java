package com.classicsage.common.enums;

import lombok.Getter;

import java.util.Arrays;

/**
 * 书籍编码枚举
 *
 * <p>对应原 Python 项目的前缀约定：
 * <ul>
 *     <li>SHUI  - 水浒传（原无前缀路由）</li>
 *     <li>HONG  - 红楼梦（原 H* 路由）</li>
 *     <li>SAN   - 三国演义（原 S* 路由）</li>
 *     <li>XI    - 西游记（原 X* 路由）</li>
 *     <li>DIY   - 用户自建图谱（原 T* + Z* 路由）</li>
 * </ul>
 *
 * @author classicsage
 */
@Getter
public enum BookCode {

    SHUI("SHUI", "水浒传", "shui", "施耐庵"),
    HONG("HONG", "红楼梦", "hong", "曹雪芹"),
    SAN("SAN", "三国演义", "san", "罗贯中"),
    XI("XI", "西游记", "xi", "吴承恩"),
    DIY("DIY", "用户自建图谱", "diy", "用户");

    /**
     * 编码（数据库存储）
     */
    private final String code;

    /**
     * 中文名称
     */
    private final String name;

    /**
     * URL 路径
     */
    private final String path;

    /**
     * 作者
     */
    private final String author;

    BookCode(String code, String name, String path, String author) {
        this.code = code;
        this.name = name;
        this.path = path;
        this.author = author;
    }

    /**
     * 根据编码查找枚举
     */
    public static BookCode of(String code) {
        return Arrays.stream(values())
                .filter(e -> e.code.equalsIgnoreCase(code))
                .findFirst()
                .orElse(null);
    }

    /**
     * 根据 URL 路径查找枚举
     */
    public static BookCode ofPath(String path) {
        return Arrays.stream(values())
                .filter(e -> e.path.equalsIgnoreCase(path))
                .findFirst()
                .orElse(null);
    }

    /**
     * 是否为四大名著（不含 DIY）
     */
    public boolean isClassic() {
        return this != DIY;
    }
}
