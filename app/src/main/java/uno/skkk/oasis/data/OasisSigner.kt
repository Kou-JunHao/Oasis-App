package uno.skkk.oasis.data

import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.min

/** 服务器时钟校正：签名里的 30 秒时间桶必须与服务端一致。 */
object OasisServerClock {
    @Volatile
    private var offsetMs: Long = 0L

    fun nowMs(): Long = System.currentTimeMillis() + offsetMs

    fun syncFromDateHeader(raw: String?) {
        if (raw.isNullOrBlank()) return
        runCatching {
            val serverMs = ZonedDateTime.parse(raw, DateTimeFormatter.RFC_1123_DATE_TIME)
                .toInstant()
                .toEpochMilli()
            offsetMs = serverMs - System.currentTimeMillis()
        }
    }
}

/** OctUtil keyed BLAKE3 签名（3.1.10+ 协议）：登录与积分提交。 */
object OasisSigner {
    private const val OCT_KEY_PREFIX = "Ys3yx=j7"
    private const val LOGIN_PATH = "/api/v1/acc/login"
    private const val SCORE_SEND_PATH = "/api/v1/acc/score/score-send"

    fun windowValue(nowMs: Long): Long = (nowMs / 30_000L) * 30L

    private fun pad8TakeLast8(value: String): String = value.padStart(8, '0').takeLast(8)

    private fun middle8(value: String): String {
        val start = ((value.length - 8) / 2).coerceIn(0, value.length)
        val end = (start + 8).coerceIn(0, value.length)
        return value.substring(start, end)
    }

    private fun pathToken(path: String): String {
        val digits = path.trim().lowercase().replace(Regex("[^a-z0-9]"), "")
        return digits.padStart(8, '0').takeLast(8)
    }

    private fun tail8(value: String): String = if (value.length <= 8) value else value.takeLast(8)

    fun normalizeAdId(adId: String): String {
        val parts = adId.split("&")
        return parts.withIndex()
            .sortedWith(compareBy<IndexedValue<String>> { it.value.substringBefore("=") }.thenBy { it.index })
            .joinToString("&") { it.value }
    }

    fun loginSign(phone: String, smsCode: String, nowMs: Long): String {
        val bucket = windowValue(nowMs)
        val payload = "authCode=$smsCode&un=$phone"
        val key = OCT_KEY_PREFIX + pad8TakeLast8(bucket.toString()) + middle8(phone) + pathToken(LOGIN_PATH)
        return Blake3Keyed.keyedHashHex(
            key.toByteArray(Charsets.UTF_8),
            payload.toByteArray(Charsets.UTF_8),
        ).substring(0, 32)
    }

    fun scoreSign(adId: String, token: String, uid: String, nowMs: Long): String {
        val bucket = windowValue(nowMs)
        val payload = normalizeAdId(adId) + bucket + tail8(token) + tail8(uid)
        val key = OCT_KEY_PREFIX + pad8TakeLast8(bucket.toString()) + middle8(token) + pathToken(SCORE_SEND_PATH)
        return Blake3Keyed.keyedHashHex(
            key.toByteArray(Charsets.UTF_8),
            payload.toByteArray(Charsets.UTF_8),
        ).substring(0, 32)
    }
}

/** 纯 Kotlin keyed BLAKE3（官方客户端使用 native 实现，这里实现完整 chunk 树）。 */
object Blake3Keyed {
    private const val CHUNK_START = 1
    private const val CHUNK_END = 2
    private const val PARENT = 4
    private const val ROOT = 8
    private const val KEYED_HASH = 16

    private val IV = intArrayOf(
        0x6a09e667, 0xbb67ae85.toInt(), 0x3c6ef372, 0xa54ff53a.toInt(),
        0x510e527f, 0x9b05688c.toInt(), 0x1f83d9ab, 0x5be0cd19,
    )
    private val PERMUTATION = intArrayOf(2, 6, 3, 10, 7, 0, 4, 13, 1, 11, 12, 5, 9, 14, 15, 8)

    private class Output(
        val cv: IntArray,
        val block: IntArray,
        val counter: Long,
        val blockLength: Int,
        val flags: Int,
    ) {
        fun chaining(): IntArray = compress(cv, block, counter, blockLength, flags).copyOfRange(0, 8)

        fun root(): ByteArray {
            val words = compress(cv, block, 0L, blockLength, flags or ROOT)
            val out = ByteArray(32)
            for (index in 0 until 32) {
                out[index] = ((words[index / 4] ushr (8 * (index % 4))) and 0xff).toByte()
            }
            return out
        }
    }

    fun keyedHash(key: ByteArray, input: ByteArray): ByteArray {
        require(key.size == 32) { "BLAKE3 keyed 模式要求 32 字节 key" }
        val keyWords = words(key, 0, key.size).copyOfRange(0, 8)
        val chunks = if (input.isEmpty()) 1 else (input.size + 1023) / 1024
        return subtree(keyWords, input, 0, chunks).root()
    }

    fun keyedHashHex(key: ByteArray, input: ByteArray): String =
        keyedHash(key, input).joinToString("") { "%02x".format(it.toInt() and 0xff) }

    private fun subtree(keyWords: IntArray, input: ByteArray, first: Int, count: Int): Output {
        if (count == 1) {
            val offset = first * 1024
            val remaining = input.size - offset
            val length = if (remaining < 1024) remaining else 1024
            val blocks = if (length <= 0) 1 else (length + 63) / 64
            var cv = keyWords
            for (index in 0 until blocks) {
                val left = length - index * 64
                val blockLength = if (left < 0) 0 else min(left, 64)
                val flags = KEYED_HASH or
                    (if (index == 0) CHUNK_START else 0) or
                    (if (index == blocks - 1) CHUNK_END else 0)
                val output = Output(
                    cv,
                    words(input, offset + index * 64, blockLength),
                    first.toLong(),
                    blockLength,
                    flags,
                )
                if (index == blocks - 1) return output
                cv = output.chaining()
            }
            error("BLAKE3 chunk 组装失败")
        }
        val leftCount = highestOneBit(count - 1)
        val leftCv = subtree(keyWords, input, first, leftCount).chaining()
        val rightCv = subtree(keyWords, input, first + leftCount, count - leftCount).chaining()
        return Output(keyWords, leftCv + rightCv, 0L, 64, KEYED_HASH or PARENT)
    }

    private fun highestOneBit(value: Int): Int {
        var result = 1
        while ((result shl 1) <= value) result = result shl 1
        return result
    }

    private fun words(bytes: ByteArray, offset: Int, length: Int): IntArray {
        val result = IntArray(16)
        val safeLength = if (length < 0) 0 else min(length, 64)
        for (index in 0 until safeLength) {
            val position = offset + index
            if (position >= bytes.size) break
            result[index / 4] = result[index / 4] or
                ((bytes[position].toInt() and 0xff) shl (8 * (index % 4)))
        }
        return result
    }

    private fun compress(cv: IntArray, block: IntArray, counter: Long, length: Int, flags: Int): IntArray {
        val state = IntArray(16)
        for (index in 0 until 8) state[index] = cv[index]
        state[8] = IV[0]
        state[9] = IV[1]
        state[10] = IV[2]
        state[11] = IV[3]
        state[12] = (counter and 0xffffffffL).toInt()
        state[13] = ((counter ushr 32) and 0xffffffffL).toInt()
        state[14] = length
        state[15] = flags
        var message = block.copyOf()

        fun mix(a: Int, b: Int, c: Int, d: Int, x: Int, y: Int) {
            state[a] = state[a] + state[b] + x
            state[d] = Integer.rotateRight(state[d] xor state[a], 16)
            state[c] = state[c] + state[d]
            state[b] = Integer.rotateRight(state[b] xor state[c], 12)
            state[a] = state[a] + state[b] + y
            state[d] = Integer.rotateRight(state[d] xor state[a], 8)
            state[c] = state[c] + state[d]
            state[b] = Integer.rotateRight(state[b] xor state[c], 7)
        }

        for (round in 0 until 7) {
            mix(0, 4, 8, 12, message[0], message[1])
            mix(1, 5, 9, 13, message[2], message[3])
            mix(2, 6, 10, 14, message[4], message[5])
            mix(3, 7, 11, 15, message[6], message[7])
            mix(0, 5, 10, 15, message[8], message[9])
            mix(1, 6, 11, 12, message[10], message[11])
            mix(2, 7, 8, 13, message[12], message[13])
            mix(3, 4, 9, 14, message[14], message[15])
            val permuted = IntArray(16) { message[PERMUTATION[it]] }
            message = permuted
        }

        return IntArray(16) { index ->
            if (index < 8) state[index] xor state[index + 8]
            else state[index] xor cv[index - 8]
        }
    }
}
