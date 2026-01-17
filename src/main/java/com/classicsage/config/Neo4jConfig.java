package com.classicsage.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.data.neo4j.core.Neo4jTemplate;
import org.springframework.data.neo4j.core.transaction.Neo4jTransactionManager;
import org.springframework.data.neo4j.repository.config.EnableNeo4jRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import org.neo4j.driver.Driver;
import org.springframework.data.neo4j.core.DatabaseSelectionProvider;

/**
 * Neo4j 配置（极简化使用）
 *
 * <p>本系统弱化 Neo4j 角色，主存全部走 MySQL。Neo4j 仅承担：
 * <ul>
 *     <li>给前端力导图返回原生图数据格式</li>
 *     <li>偶尔的多跳关系查询（>= 3 跳）</li>
 * </ul>
 *
 * <p>数据通过 RabbitMQ <code>kg.import.queue</code> 异步从 MySQL 同步而来。
 *
 * @author classicsage
 */
@Configuration
@EnableTransactionManagement
@EnableNeo4jRepositories(basePackages = "com.classicsage.neo4j.repository")
public class Neo4jConfig {

    @Bean("neo4jTransactionManager")
    public Neo4jTransactionManager neo4jTransactionManager(Driver driver,
                                                            DatabaseSelectionProvider databaseSelectionProvider) {
        return new Neo4jTransactionManager(driver, databaseSelectionProvider);
    }

    @Bean
    public Neo4jClient neo4jClient(Driver driver) {
        return Neo4jClient.create(driver);
    }

    @Bean
    public Neo4jTemplate neo4jTemplate(Neo4jClient neo4jClient) {
        return new Neo4jTemplate(neo4jClient);
    }
}
