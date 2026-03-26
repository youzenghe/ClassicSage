--[[
    Redis RAG 词汇表原子更新 Lua 脚本

    KEYS[1]      = 词汇表 Hash key（如 "rag:vocab:diy:abc123"）
    KEYS[2]      = 索引计数器 key（如 "rag:vocab:diy:abc123:counter"）
    ARGV[1]      = 词项 term
    ARGV[2]      = 文档频率增量

    返回:
        词项在词汇表中的下标（int）

    场景:
        构建 RAG 索引时，多线程并发可能导致 vocab 索引混乱。
        使用本脚本可保证：
          - 一个 term 只分配一次下标
          - 文档频率（DF）原子累加
        ZRANGE 不可重复，使用 HSET 配合 INCR 保证原子性。
--]]

local vocabKey = KEYS[1]
local counterKey = KEYS[2]
local term = ARGV[1]
local dfIncr = tonumber(ARGV[2])

-- 1. 检查 term 是否已存在
local existing = redis.call('HGET', vocabKey, term)
if existing then
    -- 已存在：解析下标 + 累加 df
    local parts = {}
    for s in string.gmatch(existing, "([^|]+)") do
        table.insert(parts, s)
    end
    local idx = tonumber(parts[1])
    local df = tonumber(parts[2]) + dfIncr
    redis.call('HSET', vocabKey, term, idx .. '|' .. df)
    return idx
end

-- 2. 不存在：分配新下标
local idx = redis.call('INCR', counterKey) - 1
redis.call('HSET', vocabKey, term, idx .. '|' .. dfIncr)
return idx
