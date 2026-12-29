package uno.skkk.oasis.data

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class OasisApiException(message: String) : Exception(message)

data class OasisLoginResult(val token: String, val uid: String)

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
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun requestBuilder(
        path: String,
        query: Map<String, String?> = emptyMap(),
        auth: Boolean = true,
    ): Request.Builder {
        val url = (baseUrl + path).toHttpUrl().newBuilder().apply {
            query.forEach { (k, v) -> if (v != null) addQueryParameter(k, v) }
        }.build()
        val builder = Request.Builder()
            .url(url)
            .header("ApplicationType", "1,1")
            .header("VersionCode", "3.1.11")
            .header("User-Agent", "Android_ilife798_3.1.11")
            .header("Accept-Encoding", "gzip")
            .header("Connection", "Keep-Alive")
            .header("Accept", "*/*")
        if (auth) {
            val token = tokenProvider() ?: throw OasisApiException("未登录")
            builder.header("Authorization", token)
        }
        return builder
    }

    private fun executeJson(request: Request): JsonObject {
        client.newCall(request).execute().use { response ->
            OasisServerClock.syncFromDateHeader(response.header("Date"))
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

    private fun get(
        path: String,
        query: Map<String, String?> = emptyMap(),
        auth: Boolean = true,
    ): JsonObject = executeJson(requestBuilder(path, query, auth).get().build())

    private fun postJson(
        path: String,
        query: Map<String, String?> = emptyMap(),
        auth: Boolean = false,
        body: JsonObject,
    ): JsonObject = executeJson(
        requestBuilder(path, query, auth)
            .header("Content-Type", "application/json")
            .post(body.toString().toRequestBody(jsonMediaType))
            .build(),
    )

    fun fetchCaptcha(s: Double, r: Long): ByteArray {
        val request = requestBuilder(
            "api/v1/captcha/",
            mapOf("s" to s.toString(), "r" to r.toString()),
            auth = false,
        ).get().build()
        client.newCall(request).execute().use { response ->
            OasisServerClock.syncFromDateHeader(response.header("Date"))
            if (!response.isSuccessful) throw OasisApiException("HTTP ${response.code}")
            return response.body?.bytes() ?: throw OasisApiException("验证码为空")
        }
    }

    fun sendSmsCode(s: Double, phone: String, captcha: String) {
        val body = JsonObject().apply {
            addProperty("s", s)
            addProperty("authCode", captcha)
            addProperty("un", phone)
        }
        postJson("api/v1/acc/login/code", auth = false, body = body)
    }

    fun login(phone: String, smsCode: String): OasisLoginResult {
        val sign = OasisSigner.loginSign(phone, smsCode, OasisServerClock.nowMs())
        val body = JsonObject().apply {
            addProperty("authCode", smsCode)
            addProperty("un", phone)
        }
        val root = postJson(
            "api/v1/acc/login",
            query = mapOf("sign" to sign),
            auth = false,
            body = body,
        )
        val al = root.obj("data")?.obj("al") ?: throw OasisApiException("登录响应缺少账号数据")
        val token = al.str("token")
        val uid = al.str("uid")
        if (token.isBlank()) throw OasisApiException("登录响应缺少 token")
        return OasisLoginResult(token = token, uid = uid)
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

    fun fetchDeviceRuntime(deviceId: String): OasisDeviceRuntime {
        val root = get("api/v1/ui/app/dev/status", mapOf("did" to deviceId, "more" to "true"))
        val data = root.obj("data")
        val device = data?.obj("device")
        val geneObj = device?.obj("gene")
        val gene = geneObj?.let {
            OasisDeviceGene(
                totalOut = it.dbl("out", 0.0),
                status = it.int("status", 99),
                mode = it.int("mode", 0),
                velocity = it.dbl("vel", 0.0),
                pulse = it.int("pluse", 0),
                error = it.int("err", 0),
                offCount = it.int("offcnt", 0),
            )
        }
        val subs = device?.arr("subs")?.mapNotNull { el ->
            el.obj()?.let { o ->
                OasisDeviceSub(out = o.dbl("out", 0.0), status = o.int("status", 0))
            }
        }.orEmpty()
        return OasisDeviceRuntime(
            id = device?.str("id").orEmpty().ifBlank { deviceId },
            online = device?.int("status", 0) == 1,
            gene = gene,
            subs = subs,
            prepay = data?.bool("prepay", false) ?: false,
        )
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

    fun submitSignIn(adId: String, baseScore: Int, weekday: Int, uid: String): OasisScoreSubmitResult {
        val body = JsonObject().apply {
            addProperty("adId", adId)
            addProperty("weekday", weekday)
            addProperty("addScore", baseScore)
            addProperty("addScoreType", 1)
        }
        return submitScore(adId = adId, uid = uid, body = body, fallbackGain = baseScore)
    }

    fun submitTask(mission: ScoreMission, uid: String): OasisScoreSubmitResult {
        val body = JsonObject().apply {
            addProperty("adId", mission.refId)
            addProperty("type", 101)
            addProperty("addScore", mission.score)
            addProperty("addScoreType", if (mission.refId == "1705776998") 2 else 4)
        }
        return submitScore(adId = mission.refId, uid = uid, body = body, fallbackGain = mission.score)
    }

    private fun submitScore(
        adId: String,
        uid: String,
        body: JsonObject,
        fallbackGain: Int,
    ): OasisScoreSubmitResult {
        val token = tokenProvider() ?: throw OasisApiException("登录状态异常，请重新登录")
        if (uid.isBlank()) throw OasisApiException("无法获取账号 UID")
        val sign = OasisSigner.scoreSign(adId, token, uid, OasisServerClock.nowMs())
        val root = postJson(
            "api/v1/acc/score/score-send",
            query = mapOf("sign" to sign, "s" to "1"),
            auth = true,
            body = body,
        )
        val message = root.str("msg", "提交成功").ifBlank { "提交成功" }
        val data = root.get("data")
        val gained = when {
            data == null || data.isJsonNull -> fallbackGain
            data.isJsonPrimitive -> runCatching { data.asInt }.getOrDefault(fallbackGain)
            data.isJsonObject -> {
                val obj = data.asJsonObject
                listOf("score", "gain", "validScore", "addScore").firstNotNullOfOrNull { key ->
                    obj.get(key)?.takeIf { it.isJsonPrimitive }?.let { runCatching { it.asInt }.getOrNull() }
                } ?: fallbackGain
            }
            else -> fallbackGain
        }
        return OasisScoreSubmitResult(success = true, message = message, gained = gained)
    }

    fun fetchScoreRecords(page: Int = 0, size: Int = 50): List<OasisScoreRecord> {
        val root = get(
            "api/v1/acc/score/score-lst",
            mapOf("page" to page.toString(), "size" to size.toString(), "hasCount" to "1"),
        )
        val arr = root.arr("data") ?: return emptyList()
        val scoreKeys = listOf("score", "spend", "changeScore", "change_score", "amount", "value", "num", "points")
        val titleKeys = listOf("msg", "name", "title", "desc", "remark", "memo", "typeName")
        val dataTitleKeys = titleKeys + listOf("adName", "adId")

        fun pickInt(o: JsonObject?, keys: List<String>): Int? {
            if (o == null) return null
            for (key in keys) {
                val e = o.get(key) ?: continue
                if (e.isJsonNull || !e.isJsonPrimitive) continue
                val value = runCatching { e.asInt }.getOrNull()
                    ?: runCatching { e.asString.trim().toInt() }.getOrNull()
                if (value != null) return value
            }
            return null
        }

        fun pickText(o: JsonObject?, keys: List<String>): String? {
            if (o == null) return null
            for (key in keys) {
                val e = o.get(key) ?: continue
                if (e.isJsonPrimitive && e.asJsonPrimitive.isString) {
                    val value = e.asString.trim()
                    if (value.isNotEmpty()) return value
                }
            }
            return null
        }

        return arr.mapNotNull { el ->
            val o = el.obj() ?: return@mapNotNull null
            val inner = o.obj("data")
            val raw = pickInt(o, scoreKeys) ?: pickInt(inner, scoreKeys) ?: 0
            val type = o.int("type", inner?.int("type", 0) ?: 0)
            val src = o.int("src", inner?.int("src", 0) ?: 0)
            val isIncome = when {
                type == 105 || type == 107 || o.has("spend") || inner?.has("spend") == true -> false
                type == 101 || src == 101 -> true
                else -> raw >= 0
            }
            val score = if (raw == 0) 0 else if (isIncome) kotlin.math.abs(raw) else -kotlin.math.abs(raw)
            val title = pickText(o, titleKeys)
                ?: pickText(inner, dataTitleKeys)
                ?: if (isIncome) "积分获得" else "积分使用"
            OasisScoreRecord(
                title = title,
                score = score,
                ctime = o.long("ctime", inner?.long("ctime", 0L) ?: 0L),
                type = type,
            )
        }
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

    private fun parseWallet(o: JsonObject, fallbackName: String = "水卡"): OasisWallet {
        val ep = o.obj("ep")
        val total = if (o.has("total")) o.dbl("total", 0.0) else o.dbl("balance", 0.0)
        return OasisWallet(
            id = o.str("id"),
            name = o.str("name").ifBlank { ep?.str("name") ?: fallbackName },
            endpointId = ep?.str("id").orEmpty(),
            total = total,
            cash = o.dbl("olCash", 0.0) + o.dbl("ofCash", 0.0),
            gift = o.dbl("olGift", 0.0) + o.dbl("ofGift", 0.0),
        )
    }

    fun fetchWallets(): List<OasisWallet> {
        val data = get(
            "api/v1/acc/wallet/owner",
            mapOf("all" to "true"),
        ).obj("data") ?: return emptyList()
        val result = mutableListOf<OasisWallet>()
        val seen = mutableSetOf<String>()
        data.obj("aw")?.let { aw ->
            val wallet = parseWallet(aw)
            if (seen.add(wallet.id.ifBlank { wallet.name })) result.add(wallet)
        }
        data.arr("eps")?.forEach { el ->
            val o = el.obj() ?: return@forEach
            val wallet = parseWallet(o)
            val key = wallet.id.ifBlank { wallet.name + "|" + wallet.endpointId }
            if (seen.add(key)) result.add(wallet)
        }
        return if (result.isEmpty()) {
            listOf(OasisWallet(total = data.dbl("total", 0.0)))
        } else {
            result
        }
    }

    fun fetchWallet(): OasisWallet? {
        return fetchWallets().firstOrNull()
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

    fun addDevice(deviceId: String) {
        get("api/v1/dev/favo", mapOf("did" to deviceId, "remove" to "0"))
    }

    fun removeDevice(deviceId: String) {
        get("api/v1/dev/favo", mapOf("did" to deviceId, "remove" to "1"))
    }
}
