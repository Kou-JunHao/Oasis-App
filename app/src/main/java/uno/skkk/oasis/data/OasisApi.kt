package uno.skkk.oasis.data

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class OasisApiException(message: String) : Exception(message)

private fun JsonElement?.obj(): JsonObject? =
    if (this != null && isJsonObject) asJsonObject else null

private fun JsonObject?.obj(key: String): JsonObject? = this?.get(key).obj()

private fun JsonObject?.arr(key: String): JsonArray? =
    this?.get(key)?.takeIf { it.isJsonArray }?.asJsonArray

private fun JsonObject?.str(key: String, def: String = ""): String {
    val e = this?.get(key) ?: return def
    if (e.isJsonNull || !e.isJsonPrimitive) return def
    return runCatching { e.asString }.getOrDefault(def)
}

private fun JsonObject?.int(key: String, def: Int = 0): Int {
    val e = this?.get(key) ?: return def
    if (e.isJsonNull || !e.isJsonPrimitive) return def
    return runCatching { e.asInt }.getOrElse {
        runCatching { e.asString.trim().toInt() }.getOrDefault(def)
    }
}

private fun JsonObject?.long(key: String, def: Long = 0L): Long {
    val e = this?.get(key) ?: return def
    if (e.isJsonNull || !e.isJsonPrimitive) return def
    return runCatching { e.asLong }.getOrElse {
        runCatching { e.asString.trim().toLong() }.getOrDefault(def)
    }
}

private fun JsonObject?.dbl(key: String, def: Double = 0.0): Double {
    val e = this?.get(key) ?: return def
    if (e.isJsonNull || !e.isJsonPrimitive) return def
    return runCatching { e.asDouble }.getOrElse {
        runCatching { e.asString.trim().toDouble() }.getOrDefault(def)
    }
}

private fun JsonObject?.bool(key: String, def: Boolean = false): Boolean {
    val e = this?.get(key) ?: return def
    if (e.isJsonNull || !e.isJsonPrimitive) return def
    return runCatching { e.asBoolean }.getOrDefault(def)
}

class OasisApi(private val tokenProvider: () -> String?) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val baseUrl = "https://i.ilife798.com/"

    private fun get(path: String, query: Map<String, String?> = emptyMap()): JsonObject {
        val token = tokenProvider() ?: throw OasisApiException("未登录")
        val url = (baseUrl + path).toHttpUrl().newBuilder().apply {
            query.forEach { (k, v) -> if (v != null) addQueryParameter(k, v) }
        }.build()
        val request = Request.Builder()
            .url(url)
            .header("ApplicationType", "1,1")
            .header("VersionCode", "3.1.11")
            .header("User-Agent", "Android_ilife798_3.1.11")
            .header("Authorization", token)
            .header("Accept-Encoding", "gzip")
            .header("Connection", "Keep-Alive")
            .header("Accept", "*/*")
            .get()
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw OasisApiException("HTTP ${response.code}")
            val text = response.body?.string().orEmpty()
            if (text.isBlank()) throw OasisApiException("服务器返回空响应")
            val root = try {
                JsonParser.parseString(text).asJsonObject
            } catch (_: Throwable) {
                throw OasisApiException("响应不是有效 JSON")
            }
            val code = if (root.has("code")) root.int("code", 0) else 0
            if (code != 0) {
                val msg = root.str("msg", "请求失败（code=$code）")
                if (code == -99) throw OasisApiException("登录状态已过期")
                throw OasisApiException(msg)
            }
            return root
        }
    }

    fun fetchViewInfo(): OasisUser? {
        val data = get("api/v1/acc/view-info").obj("data") ?: return null
        return OasisUser(
            id = data.str("id"),
            name = data.str("name"),
            phone = data.str("pn"),
            avatar = data.str("img"),
        )
    }

    fun fetchDevices(): List<OasisDevice> {
        val root = get("api/v1/ui/app/master")
        val data = root.obj("data") ?: return emptyList()
        val favos = data.arr("favos") ?: return emptyList()
        val devices = favos.mapNotNull { el ->
            val o = el.obj() ?: return@mapNotNull null
            val ep = o.obj("ep")
            val addr = o.obj("addr")
            val gene = o.obj("gene")
            val bm = o.obj("bm")
            val id = o.str("id")
            if (id.isBlank()) return@mapNotNull null
            val geneStatus = gene?.int("status", 99)
            OasisDevice(
                id = id,
                name = o.str("name").ifBlank { ep?.str("name") ?: "设备" },
                endpointId = ep?.str("id").orEmpty(),
                endpointName = ep?.str("name").orEmpty(),
                address = addr?.str("detail").orEmpty(),
                image = bm?.str("img").orEmpty(),
                geneStatus = geneStatus ?: -1,
                // master 接口的 status=1 表示在线；gene.status != 99 表示正在运行（与 Flutter 版解析一致）
                online = o.int("status", 0) == 1,
                running = geneStatus?.let { it != 99 },
            )
        }
        return devices
    }

    fun fetchScore(): OasisScore {
        val data = get("api/v1/acc/score/mission-lst").obj("data") ?: return OasisScore()
        val info = data.obj("accScoreRsp")
        val valid = info.int("validScore", 0)
        val total = info.int("totalScore", valid)
        val missions = data.arr("missions")?.mapNotNull { el ->
            val o = el.obj() ?: return@mapNotNull null
            val refId = o.str("refId").trim()
            if (refId.isEmpty()) return@mapNotNull null
            ScoreMission(
                refId = refId,
                name = o.str("name").ifBlank { o.str("title") }.ifBlank { "任务" },
                score = o.int("score", 0),
                limit = o.int("limit", 0),
            )
        }.orEmpty()
        val limits = mutableMapOf<String, Int>()
        fun readLimits(arr: JsonArray?) {
            arr?.forEach { el ->
                val o = el.obj() ?: return@forEach
                val refId = o.str("refId").trim()
                if (refId.isNotEmpty()) limits[refId] = o.int("limit", 0)
            }
        }
        readLimits(info.arr("limits"))
        readLimits(data.arr("limits"))
        val dailyRsp = data.obj("dailyRSP")
        val weekMask = info.obj("daily")?.int("week", 0) ?: 0
        return OasisScore(
            validScore = valid,
            totalScore = total,
            missions = missions,
            dailyAdId = dailyRsp.str("adId", ""),
            dailyBaseScore = dailyRsp.int("score", 0),
            weekMask = weekMask,
            limits = limits,
        )
    }

    fun fetchOrders(): List<OasisOrder> {
        val root = get("api/v1/bill/lst-owner", mapOf("page" to "0", "size" to "20"))
        val arr = root.arr("data") ?: return emptyList()
        return arr.mapNotNull { el ->
            val o = el.obj() ?: return@mapNotNull null
            val id = o.str("id")
            val message = o.str("msg").ifBlank { o.str("message") }.ifBlank { "订单" }
            OasisOrder(
                id = id.ifBlank { message },
                message = message,
                payment = o.dbl("payment", 0.0),
                ctime = o.long("ctime", 0L),
                status = o.int("status", 0),
            )
        }
    }

    fun fetchWallet(): OasisWallet? {
        val data = get("api/v1/acc/wallet/owner").obj("data") ?: return null
        val w = data.obj("aw") ?: data.arr("eps")?.firstOrNull()?.obj()
        if (w == null) {
            return OasisWallet(total = data.dbl("total", 0.0))
        }
        val total = if (w.has("total")) w.dbl("total", 0.0) else w.dbl("balance", 0.0)
        return OasisWallet(
            total = total,
            cash = w.dbl("olCash", 0.0) + w.dbl("ofCash", 0.0),
            gift = w.dbl("olGift", 0.0) + w.dbl("ofGift", 0.0),
        )
    }

    fun startDevice(deviceId: String) {
        get(
            "api/v1/dev/start",
            mapOf(
                "did" to deviceId,
                "upgrade" to "true",
                "ptype" to "91",
                "rcp" to "false",
            ),
        )
    }

    fun stopDevice(deviceId: String) {
        get("api/v1/dev/end", mapOf("did" to deviceId))
    }
}
