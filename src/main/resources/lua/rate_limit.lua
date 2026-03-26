--[[
    Redis 滑动窗口限流 Lua 脚本

    KEYS[1]      = 限流 key（如 "ratelimit:deepseek:ip:1.2.3.4"）
    ARGV[1]      = 当前时间戳（毫秒）
    ARGV[2]      = 窗口大小（毫秒，例如 60000 = 1 分钟）
    ARGV[3]      = 窗口内最大请求数

    返回:
        1   = 允许通过
        0   = 拒绝（超过限额）

    实现思路:
        使用 Redis 有序集合（ZSET），score 为时间戳。
        每次请求：
          1) 移除窗口外的旧请求
          2) 统计当前窗口内的请求数
          3) 若未超过限额，则记入并返回 1；否则返回 0
        窗口外的数据会在每次请求时清理，避免无限增长。
--]]

local key = KEYS[1]
local now = tonumber(ARGV[1])
local windowMs = tonumber(ARGV[2])
local limit = tonumber(ARGV[3])

-- 1. 移除窗口外的过期数据
redis.call('ZREMRANGEBYSCORE', key, 0, now - windowMs)

-- 2. 统计当前窗口的请求数
local count = redis.call('ZCARD', key)

-- 3. 判断是否超额
if count >= limit then
    return 0
end

-- 4. 记入新请求（score = 时间戳, member = 唯一值确保不重复）
redis.call('ZADD', key, now, now .. '-' .. math.random(1000000))

-- 5. 设置 key 的 TTL，避免 key 永久存在
redis.call('PEXPIRE', key, windowMs)

return 1
