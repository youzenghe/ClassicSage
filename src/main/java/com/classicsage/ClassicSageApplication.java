package com.classicsage;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.neo4j.repository.config.EnableNeo4jRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 四大名著智能可视化推演平台 - 启动类
 *
 * <p>核心能力：
 * <ul>
 *     <li>四大名著（红楼/水浒/三国/西游）人物关系知识图谱</li>
 *     <li>图谱 DIY：用户上传文本或输入书名，自动生成关系图</li>
 *     <li>Text2SQL 智能问答（DeepSeek 驱动）</li>
 *     <li>Multi-Agent 协作分析</li>
 *     <li>RAG 增强检索</li>
 * </ul>
 *
 * @author classicsage
 */
@EnableAsync
@EnableCaching
@SpringBootApplication
@MapperScan("com.classicsage.mapper")
@EntityScan(basePackages = {"com.classicsage.entity", "com.classicsage.neo4j.node"})
@EnableNeo4jRepositories(basePackages = "com.classicsage.neo4j.repository")
public class ClassicSageApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClassicSageApplication.class, args);
        System.out.println("""

                  _____ _               _      ____             \s
                 / ____| |             (_)    / ___|            \s
                | |    | | __ _ ___ ___ _  __| (___   __ _  __ _\s
                | |    | |/ _` / __/ __| |/ __\\___ \\ / _` |/ _` |
                | |____| | (_| \\__ \\__ \\ | (__ ____) | (_| | (_| |
                 \\_____|_|\\__,_|___/___/_|\\___|_____/ \\__,_|\\__, |
                                                              __/ |
                  四大名著智能可视化推演平台 (v1.0.0)         |___/\s
                """);
    }
}
