package com.classicsage.engine;

import com.classicsage.client.DeepSeekClient;
import com.classicsage.entity.Text2SqlLog;
import com.classicsage.mapper.Text2SqlLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Text2SQL 引擎
 *
 * <p>核心能力：将自然语言问题转换为可执行的 MySQL 查询，并执行返回结果。
 *
 * <p>替代原 Python 系统的 Text2Cypher 引擎，配合 MySQL 主存策略。
 *
 * @author classicsage
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class Text2SqlEngine {

    private final DeepSeekClient deepSeekClient;
    private final JdbcTemplate jdbcTemplate;
    private final Text2SqlLogMapper text2SqlLogMapper;

    @Value("${classicsage.text2sql.temperature:0.3}")
    private Double temperature;

    @Value("${classicsage.text2sql.max-tokens:1000}")
    private Integer maxTokens;

    /**
     * MySQL Schema 上下文（提供给 LLM）
     */
    private static final String SCHEMA_CONTEXT = """
            ## MySQL 表结构

            ### 表 t_person 人物表
            字段: id (主键), book_code (书籍编码), name (人物名), category (阵营), category_index (阵营序号), diy_uuid (DIY 图谱标识)

            ### 表 t_relation 关系表
            字段: id, book_code, source_id (源人物 ID), source_name (源人物名), target_id (目标人物 ID), target_name (目标人物名), relation_type (标准化关系), relation_original (原始关系), diy_uuid
            语义: 行 (source_name, target_name, relation_type) 表示 "source_name 是 target_name 的 relation_type"
            例如：(宋江, 武松, 兄弟) 表示 "宋江是武松的兄弟"

            ### 书籍编码 book_code
            SHUI=水浒传  HONG=红楼梦  SAN=三国演义  XI=西游记  DIY=用户自建

            ### 同义词归一化
            哥哥/弟弟/兄长 → 兄弟       老婆/妻子/夫人 → 妻
            老公/相公/丈夫 → 夫         爸爸/爹/父 → 父亲
            妈妈/娘/母 → 母亲           师傅/老师 → 师父
            徒儿/弟子/学生 → 徒弟       朋友/挚友 → 朋友

            ### 阵营 category
            水浒：天罡, 地煞, 朝廷, 祝家庄, 曾头市, 大名府, 其他
            红楼：贾家荣国府, 贾家宁国府, 王家, 史家, 薛家, 林家, 其他
            三国：魏国, 蜀国, 吴国, 群雄
            西游：取经, 天庭, 妖魔鬼怪, 朝廷, 亲戚, 其他
            """;

    /**
     * 自然语言查询模式
     */
    private static final String QUERY_PATTERNS = """
            ## 自然语言问法 → SQL 模板

            1. "A的X是谁" / "谁是A的X" / "A的X有哪些"
               (人物 source 是 A 是 target 的 X)
               SELECT * FROM t_relation WHERE book_code = ? AND target_name = 'A' AND relation_type = 'X';

            2. "A有X吗" / "A有几个X"
               同模式 1，前端计数

            3. "A和B什么关系"
               SELECT * FROM t_relation WHERE book_code = ?
               AND ((source_name = 'A' AND target_name = 'B') OR (source_name = 'B' AND target_name = 'A'));

            4. "A是谁的X"
               SELECT * FROM t_relation WHERE book_code = ? AND source_name = 'A' AND relation_type = 'X';

            5. "列出X阵营的人"
               SELECT * FROM t_person WHERE book_code = ? AND category = 'X';

            6. "A的所有关系"
               SELECT * FROM t_relation WHERE book_code = ?
               AND (source_name = 'A' OR target_name = 'A');

            7. 多跳查询「A 师父的徒弟」
               用子查询或 JOIN：
               SELECT r2.* FROM t_relation r1, t_relation r2
               WHERE r1.book_code = ? AND r1.source_name = 'A' AND r1.relation_type = '师父'
               AND r2.book_code = r1.book_code AND r2.target_name = r1.target_name AND r2.relation_type = '徒弟';
            """;

    /**
     * 构造完整的 System Prompt
     */
    private String buildSystemPrompt(String bookCode) {
        return String.format("""
                你是 MySQL 查询专家，负责把中文自然语言问题转换为 SELECT SQL 语句。

                %s

                %s

                ## 严格规则
                1. 当前查询的书籍编码：%s
                2. 只输出一条 SELECT SQL，放在 ```sql 代码块中
                3. 不要 INSERT/UPDATE/DELETE/DROP 等修改语句
                4. 必须带 book_code 过滤条件：WHERE book_code = '%s'
                5. 关系词必须先做同义词归一化（如「哥哥」→「兄弟」）
                6. 不在同义词表中的关系，原样使用
                7. 数据可能只存单向，遇到对称关系（兄弟/朋友/敌人）用 OR 双向查询
                8. 查询限制最多返回 100 条：LIMIT 100
                9. 不输出任何说明文字，只输出 SQL
                """, SCHEMA_CONTEXT, QUERY_PATTERNS,
                bookCode == null ? "DIY" : bookCode,
                bookCode == null ? "DIY" : bookCode);
    }

    /**
     * 自然语言转 SQL（不执行）
     */
    public String generateSql(String question, String bookCode) {
        if (question == null || question.isBlank()) {
            return "";
        }
        try {
            String response = deepSeekClient.chat(buildSystemPrompt(bookCode), question, temperature, maxTokens);
            return extractSql(response);
        } catch (Exception e) {
            log.warn("[Text2SQL] 生成 SQL 失败 question={}, msg={}", question, e.getMessage());
            return "";
        }
    }

    /**
     * 自然语言转 SQL 并执行
     *
     * @return Map { sql: 生成的 SQL, rows: 查询结果列表, success: 是否成功 }
     */
    public Map<String, Object> executeQuery(String question, String bookCode) {
        long start = System.currentTimeMillis();
        Map<String, Object> result = new HashMap<>();
        String sql = "";
        Text2SqlLog logEntity = new Text2SqlLog()
                .setBookCode(bookCode)
                .setQuestion(question);

        try {
            sql = generateSql(question, bookCode);
            result.put("sql", sql);

            if (sql.isBlank() || !isSafeSelect(sql)) {
                result.put("success", false);
                result.put("error", "生成的 SQL 不合法或非 SELECT 语句");
                logEntity.setSqlValid(0).setErrorMessage("非 SELECT 或不合法");
                return result;
            }

            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
            result.put("rows", rows);
            result.put("success", true);
            result.put("rowCount", rows.size());

            logEntity.setGeneratedSql(sql).setSqlValid(1).setResultRows(rows.size());
            return result;

        } catch (Exception e) {
            log.warn("[Text2SQL] 执行失败 sql={}, msg={}", sql, e.getMessage());
            result.put("success", false);
            result.put("error", e.getMessage());
            logEntity.setGeneratedSql(sql).setSqlValid(0).setErrorMessage(e.getMessage());
            return result;
        } finally {
            logEntity.setElapsedMs(System.currentTimeMillis() - start);
            try {
                text2SqlLogMapper.insert(logEntity);
            } catch (Exception ignored) {
            }
        }
    }

    /**
     * 从 LLM 输出中抽取 SQL
     */
    private String extractSql(String content) {
        if (content == null) {
            return "";
        }

        // 1. 优先从 ```sql 代码块中抽取
        Pattern p = Pattern.compile("```(?:sql)?\\s*\\n?(.*?)\\n?\\s*```",
                Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(content);
        if (m.find()) {
            return m.group(1).trim().replaceAll(";\\s*$", "");
        }

        // 2. 寻找以 SELECT 开头的行
        for (String line : content.split("\\n")) {
            String trimmed = line.trim();
            if (trimmed.toUpperCase().startsWith("SELECT")) {
                return trimmed.replaceAll(";\\s*$", "");
            }
        }
        return "";
    }

    /**
     * 校验 SQL 是否为安全的 SELECT 查询
     */
    private boolean isSafeSelect(String sql) {
        if (sql == null) {
            return false;
        }
        String upper = sql.trim().toUpperCase();
        if (!upper.startsWith("SELECT")) {
            return false;
        }
        String[] forbidden = {"INSERT", "UPDATE", "DELETE", "DROP", "ALTER", "TRUNCATE", "CREATE", "GRANT"};
        for (String word : forbidden) {
            // 简单判断关键字（避免错杀字段名包含 INSERT 之类的情况，使用单词边界）
            if (upper.matches(".*\\b" + word + "\\b.*")) {
                return false;
            }
        }
        return true;
    }
}
