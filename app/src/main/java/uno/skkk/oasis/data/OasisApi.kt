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

class OasisApiException(
    message: String,
    val authExpired: Boolean = false,
) : Exception(message)

/** 全局登录失效事件：任意 OasisApi 实例收到 -99 / 401 时通知当前 ViewModel 回到登录页。 */
object OasisAuthBus {
    @Volatile
    var onExpired: (() -> Unit)? = null

    fun notifyExpired() {
        onExpired?.invoke()
    }
}

internal fun isAuthExpiredResponse(httpCode: Int, apiCode: Int, authenticated: Boolean): Boolean =
    authenticated && (httpCode == 401 || apiCode == -99)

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

private fun JsonObject?.intOrNull(key: String): Int? {
    val e = this?.get(key) ?: return null
    if (e.isJsonNull || !e.isJsonPrimitive) return null
    return runCatching { e.asInt }.getOrElse {
        runCatching { e.asString.trim().toInt() }.getOrNull()
    }
}

private fun JsonObject?.long(key: String, def: Long = 0L): Long {
    val e = this?.get(key) ?: return def
    if (e.isJsonNull || !e.isJsonPrimitive) return def
    return runCatching { e.asLong }.getOrElse {
        runCatching { e.asString.trim().toLong() }.getOrDefault(def)
    }
}

internal fun parsePayChannels(root: JsonObject?): List<OasisPayChannel> {
    val channels = root?.obj("data")?.arr("channels") ?: return emptyList()
    return channels.mapNotNull { el ->
        val o = el.obj() ?: return@mapNotNull null
        val type = o.int("type", -1)
        if (type <= 0) return@mapNotNull null
        OasisPayChannel(
            type = type,
            name = o.str("name").ifBlank { "支付方式 $type" },
            description = o.str("desc"),
            activity = o.str("activity"),
            imageUrl = o.str("imgUrl"),
        )
    }
}

internal fun parseCollectionInfo(node: JsonObject?): OasisCollectionInfo? {
    node ?: return null
    return OasisCollectionInfo(
        type = node.int("type", 0),
        accType = node.int("accType", 0),
        status = node.int("status", 0),
        oid = node.str("oid"),
        pkName = node.str("pkName"),
        pkPn = node.str("pkPn"),
        bkName = node.str("bkName"),
        bkNo = node.str("bkNo"),
        bkCode = node.str("bkCode"),
        holder = node.str("holder"),
        socialCode = node.str("socialCode"),
        socialName = node.str("socialName"),
    )
}

internal fun parseAgreementChannels(root: JsonObject?): List<OasisAgreementChannel> {
    val channels = root?.obj("data")?.arr("channels") ?: return emptyList()
    return channels.mapNotNull { el ->
        val o = el.obj() ?: return@mapNotNull null
        val type = o.int("type", -1)
        if (type <= 0) return@mapNotNull null
        OasisAgreementChannel(
            type = type,
            name = o.str("name").ifBlank { agreementTypeLabel(type) },
            description = o.str("desc"),
            seq = o.int("seq", 0),
            id = o.str("id"),
        )
    }.sortedBy { it.seq }
}

internal fun parseAgreementSign(root: JsonObject?): OasisAgreementSign {
    val data = root?.obj("data")
    return OasisAgreementSign(
        sign = data?.str("sign").orEmpty(),
        status = data?.int("status", 0) ?: 0,
        type = data?.int("type", 0) ?: 0,
        appId = data?.str("appId").orEmpty(),
        code = data?.str("code").orEmpty(),
        orderId = data?.str("oId").orEmpty().ifBlank { data?.str("oid").orEmpty() },
        liabilityId = data?.str("lId").orEmpty().ifBlank { data?.str("lid").orEmpty() },
    )
}

internal fun agreementTypeLabel(type: Int): String = when (type) {
    10 -> "微信"
    20 -> "支付宝"
    40 -> "云闪付"
    else -> "渠道 $type"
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

private fun JsonArray?.intList(): List<Int> = this?.mapNotNull { e ->
    if (e != null && e.isJsonPrimitive) {
        runCatching { e.asInt }.getOrElse {
            runCatching { e.asString.trim().toInt() }.getOrNull()
        }
    } else {
        null
    }
}.orEmpty()

private fun JsonArray?.strList(): List<String> = this?.mapNotNull { e ->
    if (e != null && e.isJsonPrimitive) {
        runCatching { e.asString }.getOrNull()?.trim()?.takeIf { it.isNotEmpty() }
    } else {
        null
    }
}.orEmpty()

class OasisApi(
    private val clientVersionProvider: () -> String = { OasisClientVersion.current() },
    private val onAuthExpired: () -> Unit = { OasisAuthBus.notifyExpired() },
    private val tokenProvider: () -> String?,
) {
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
            .header("VersionCode", clientVersionProvider())
            .header("User-Agent", "Android_ilife798_${clientVersionProvider()}")
            .header("Connection", "Keep-Alive")
            .header("Accept", "*/*")
        if (auth) {
            val token = tokenProvider() ?: throw OasisApiException("未登录")
            builder.header("Authorization", token)
        }
        return builder
    }

    private fun executeJson(request: Request): JsonObject {
        val authenticated = request.header("Authorization") != null
        client.newCall(request).execute().use { response ->
            OasisServerClock.syncFromDateHeader(response.header("Date"))
            if (!response.isSuccessful) {
                if (isAuthExpiredResponse(response.code, 0, authenticated)) {
                    onAuthExpired()
                    throw OasisApiException("登录状态已过期", authExpired = true)
                }
                throw OasisApiException("HTTP ${response.code}")
            }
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
                if (isAuthExpiredResponse(200, code, authenticated)) {
                    onAuthExpired()
                    throw OasisApiException("登录状态已过期", authExpired = true)
                }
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
            useScore = data.intOrNull("useScore"),
            payPwd = data.str("payPwd"),
            collectionInfo = parseCollectionInfo(data.obj("cas")),
        )
    }

    /** 收款账户设置：图形验证码 + 短信验证码。 */
    fun sendCollectionSmsCode(seed: Double, captcha: String) {
        val body = JsonObject().apply {
            addProperty("s", seed)
            addProperty("authCode", captcha)
        }
        postJson("api/v1/acc/cac/code", auth = true, body = body)
    }

    /** UpdateAccountSettingParm：smsCode + cas（字段按官方 CollectingAccountSettingInfo）。 */
    fun updateCollectionInfo(smsCode: String, info: OasisCollectionInfo) {
        val cas = JsonObject().apply {
            addProperty("type", info.type)
            if (info.accType != 0) addProperty("accType", info.accType)
            if (info.oid.isNotBlank()) addProperty("oid", info.oid)
            if (info.pkName.isNotBlank()) addProperty("pkName", info.pkName)
            if (info.pkPn.isNotBlank()) addProperty("pkPn", info.pkPn)
            if (info.bkName.isNotBlank()) addProperty("bkName", info.bkName)
            if (info.bkNo.isNotBlank()) addProperty("bkNo", info.bkNo)
            if (info.bkCode.isNotBlank()) addProperty("bkCode", info.bkCode)
            if (info.holder.isNotBlank()) addProperty("holder", info.holder)
            if (info.socialCode.isNotBlank()) addProperty("socialCode", info.socialCode)
            if (info.socialName.isNotBlank()) addProperty("socialName", info.socialName)
        }
        val body = JsonObject().apply {
            addProperty("smsCode", smsCode)
            add("cas", cas)
        }
        postJson("api/v1/acc/upt", auth = true, body = body)
    }

    /** 官方免密支付签约渠道：GET /api/v1/ui/app/acc-pgas?eid= */
    fun fetchAgreementChannels(endpointId: String): List<OasisAgreementChannel> =
        parseAgreementChannels(get("api/v1/ui/app/acc-pgas", mapOf("eid" to endpointId)))

    /** 官方获取签约参数：GET /api/v1/ui/app/sign-pga?eid=&type= */
    fun requestAgreementSign(endpointId: String, type: Int): OasisAgreementSign =
        parseAgreementSign(
            get(
                "api/v1/ui/app/sign-pga",
                mapOf("eid" to endpointId, "type" to type.toString()),
            ),
        )

    /** 官方查询签约状态：GET /api/v1/ui/app/pga-check?eid=&cardNo=&isCombine= */
    fun checkAgreement(endpointId: String, cardNo: String = "", isCombine: Boolean = false): OasisAgreementSign =
        parseAgreementSign(
            get(
                "api/v1/ui/app/pga-check",
                mapOf(
                    "eid" to endpointId,
                    "cardNo" to cardNo,
                    "isCombine" to isCombine.toString(),
                ),
            ),
        )

    /** 官方解约：GET /api/v1/pga/unsign-owner */
    fun unsignAgreement() {
        get("api/v1/pga/unsign-owner")
    }

    /** 官方「修改昵称」：POST /api/v1/acc/upt，body 为 ModifyUserInfoParm 的 name 字段。 */
    fun updateNickname(name: String) = updateUserInfo { addProperty("name", name) }

    /** ModifyUserInfoParm.useScore：0 关闭、1 开启设备支付积分抵扣。 */
    fun updateUseScore(enabled: Boolean) = updateUserInfo {
        addProperty("useScore", if (enabled) 1 else 0)
    }

    /** ModifyUserInfoParm.newPayPwd / oriPayPwd：设置或修改交易密码。 */
    fun updatePayPassword(newPassword: String, oldPassword: String? = null) = updateUserInfo {
        addProperty("newPayPwd", newPassword)
        if (!oldPassword.isNullOrBlank()) addProperty("oriPayPwd", oldPassword)
    }

    /** ModifyUserInfoParm.resetPayPwd：官方短信重置交易密码。 */
    fun resetPayPassword() = updateUserInfo {
        addProperty("resetPayPwd", true)
    }

    /** GET /api/v1/acc/clear-payPwd?payPwd=：关闭交易密码。 */
    fun clearPayPassword(payPwd: String) {
        get("api/v1/acc/clear-payPwd", mapOf("payPwd" to payPwd))
    }

    private fun updateUserInfo(configure: JsonObject.() -> Unit) {
        val body = JsonObject().apply(configure)
        postJson("api/v1/acc/upt", auth = true, body = body)
    }

    /** 官方支付方式按账单动态返回：GET /api/v1/bill/pay/channels?id=<billId>。 */
    fun fetchPayChannels(billId: String): List<OasisPayChannel> =
        parsePayChannels(get("api/v1/bill/pay/channels", mapOf("id" to billId)))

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
                id = o.str("id").trim(),
                desc = o.str("desc").trim(),
                url = o.str("url").trim(),
                type = o.int("type", 0),
                atype = o.int("atype", 0),
                mtype = o.int("mtype", 0),
                apply = o.arr("apply").intList(),
                stype = o.arr("stype").intList(),
                range = o.arr("range").intList(),
                imgs = o.arr("imgs").strList(),
                validTime = o.int("validTime", 0),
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
        val signInRules = dailyRsp.arr("config")?.mapNotNull { el ->
            val o = el.obj() ?: return@mapNotNull null
            val rule = o.int("rule", 0)
            val score = o.int("score", 0)
            if (rule <= 0 || score <= 0) return@mapNotNull null
            ScoreSignInRule(
                weekMask = rule,
                score = score,
                message = o.str("msg", "").trim(),
            )
        }.orEmpty()
        return OasisScore(
            validScore = valid,
            totalScore = total,
            missions = missions,
            dailyAdId = dailyRsp.str("adId", ""),
            dailyBaseScore = dailyRsp.int("score", 0),
            weekMask = weekMask,
            limits = limits,
            signInRules = signInRules,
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

    fun fetchOrders(): List<OasisOrder> = fetchOrdersPage(0, 20).orders

    fun fetchOrdersPage(page: Int, size: Int, status: Int? = null): OasisOrdersPage {
        val query = buildMap {
            put("page", page.toString())
            put("size", size.toString())
            put("hasCount", "true")
            if (status != null) put("status", status.toString())
        }
        val root = get("api/v1/bill/lst-owner", query)
        val arr = root.arr("data")
        val orders = arr?.mapNotNull { el ->
            val o = el.obj() ?: return@mapNotNull null
            val id = o.str("id")
            val message = o.str("msg").ifBlank { o.str("message") }.ifBlank { "订单" }
            OasisOrder(
                id = id.ifBlank { message },
                message = message,
                payment = o.dbl("payment", 0.0),
                ctime = o.long("ctime", 0L),
                status = o.int("status", 0),
                category = o.int("cata", 0),
                type = o.int("type", 0),
                direction = o.int("dir", 1),
                utime = o.long("utime", o.long("ctime", 0L)),
                endpointName = o.obj("ep")?.str("name").orEmpty(),
                deviceName = o.obj("dev")?.str("name").orEmpty(),
            )
        }.orEmpty()
        val totalElement = root.get("size")
        val total = when {
            totalElement != null && totalElement.isJsonPrimitive -> {
                runCatching { totalElement.asInt }.getOrNull()
                    ?: runCatching { totalElement.asString.trim().toInt() }.getOrNull()
                    ?: orders.size
            }
            else -> orders.size
        }
        return OasisOrdersPage(
            orders = OasisOrderPolicy.sortedNewestFirst(orders),
            total = total,
        )
    }

    fun fetchOrderDetail(orderId: String): OasisOrderDetail? {
        val root = get("api/v1/bill/view-full", mapOf("id" to orderId))
        val data = root.obj("data") ?: return null
        val bill = data.obj("bill") ?: data
        val owner = bill.obj("owner")
        val products = bill.arr("prds")?.mapNotNull { el ->
            val o = el.obj() ?: return@mapNotNull null
            OasisOrderProduct(
                id = o.str("id"),
                name = o.str("name").ifBlank { "商品" },
                count = o.int("count", 1),
                price = o.dbl("curPrice", o.dbl("price", 0.0)),
                originalPrice = o.get("ogiPrice")
                    ?.takeIf { !it.isJsonNull && it.isJsonPrimitive }
                    ?.let { runCatching { it.asDouble }.getOrNull() },
            )
        }.orEmpty()
        return OasisOrderDetail(
            id = bill.str("id").ifBlank { orderId },
            message = bill.str("msg").ifBlank { "订单" },
            payment = bill.dbl("payment", 0.0),
            ctime = bill.long("ctime", 0L),
            status = bill.int("status", 0),
            category = bill.int("cata", 0),
            type = bill.int("type", 0),
            ownerName = owner?.str("name").orEmpty(),
            ownerPhone = owner?.str("pn").orEmpty(),
            utime = bill.long("utime", bill.long("ctime", 0L)),
            direction = bill.int("dir", 1),
            discount = bill.dbl("discount", 0.0),
            note = bill.str("note"),
            endpointName = bill.obj("ep")?.str("name").orEmpty(),
            deviceName = bill.obj("dev")?.str("name").orEmpty(),
            products = products,
        )
    }

    /**
     * 取消订单（旧 Oasis 使用 bill/cancel；不在官方 3.1.11 Retrofit 清单中）。
     * 仅调用方确认状态为未付款/待确认时使用，失败会抛出 OasisApiException 供界面提示。
     */
    fun cancelOrder(orderId: String) {
        if (orderId.isBlank()) throw OasisApiException("订单号为空")
        val body = JsonObject().apply { addProperty("id", orderId) }
        postJson("api/v1/bill/cancel", auth = true, body = body)
    }

    fun fetchWalletDetail(walletId: String): OasisWalletDetail? {
        val data = get("api/v1/acc/wallet/detail", mapOf("id" to walletId)).obj("data") ?: return null
        val ep = data.obj("ep")
        return OasisWalletDetail(
            id = data.str("id").ifBlank { walletId },
            name = ep?.str("name").orEmpty().ifBlank { "水卡" },
            total = data.dbl("total", 0.0),
            onlineCash = data.dbl("olCash", 0.0),
            onlineGift = data.dbl("olGift", 0.0),
            offlineCash = data.dbl("ofCash", 0.0),
            offlineGift = data.dbl("ofGift", 0.0),
            updateTime = data.long("utime", 0L),
        )
    }

    fun fetchRechargeProducts(endpointId: String): List<OasisRechargeProduct> {
        val root = get(
            "api/v1/prd/lst",
            mapOf(
                "eid" to endpointId,
                "type" to "1",
                "status" to "1",
                "all" to "false",
                "did" to "",
                "page" to "0",
                "size" to "100",
                "hasCount" to "false",
            ),
        )
        val arr = root.arr("data") ?: return emptyList()
        return arr.mapNotNull { el ->
            val o = el.obj() ?: return@mapNotNull null
            val id = o.str("id").trim()
            if (id.isEmpty()) return@mapNotNull null
            OasisRechargeProduct(
                id = id,
                name = o.str("name").ifBlank { "充值" },
                price = o.dbl("curPrice", 0.0),
                originPrice = o.get("ogiPrice")
                    ?.takeIf { !it.isJsonNull && it.isJsonPrimitive }
                    ?.let { runCatching { it.asDouble }.getOrNull() },
                description = o.str("desc").trim(),
            )
        }
    }

    fun fetchHelpLinks(): List<Pair<String, String>> {
        val root = get("h5/data.json", auth = false)
        val arr = root.arr("data") ?: return emptyList()
        return arr.mapNotNull { el ->
            val o = el.obj() ?: return@mapNotNull null
            val title = o.str("title").trim()
            val url = o.str("url").trim()
            if (title.isEmpty() || url.isEmpty()) {
                null
            } else {
                title to if (url.startsWith("http")) url else "https://i.ilife798.com$url"
            }
        }
    }

    /** 调用官方 sys/ticket 获取在线客服票据；autoDestroy=false 与官方 App 默认行为一致。 */
    fun fetchSupportTicket(autoDestroy: Boolean = false): String {
        val body = JsonObject().apply { addProperty("autoDestroy", autoDestroy) }
        val root = postJson("api/v1/sys/ticket", auth = true, body = body)
        val data = root.get("data") ?: throw OasisApiException("客服票据为空")
        val ticket = when {
            data.isJsonNull -> ""
            data.isJsonPrimitive -> runCatching { data.asString }.getOrDefault("")
            data.isJsonObject -> data.asJsonObject.str("ticket").ifBlank { data.asJsonObject.str("data") }
            else -> ""
        }.trim()
        if (ticket.isEmpty()) throw OasisApiException("客服票据为空")
        return ticket
    }

    fun createRechargeOrder(
        endpointId: String,
        ownerId: String,
        productId: String,
        count: Int = 1,
        note: String = "钱包充值",
    ): String {
        val body = JsonObject().apply {
            addProperty("cata", 1)
            add("contact", JsonObject().apply { addProperty("id", ownerId) })
            add("ep", JsonObject().apply { addProperty("id", endpointId) })
            addProperty("note", note)
            add("owner", JsonObject().apply { addProperty("id", ownerId) })
            add(
                "prds",
                JsonArray().apply {
                    add(
                        JsonObject().apply {
                            addProperty("id", productId)
                            addProperty("count", count)
                        },
                    )
                },
            )
        }
        val root = postJson("api/v1/bill/save", auth = true, body = body)
        val data = root.get("data")
        val orderId = when {
            data == null || data.isJsonNull -> ""
            data.isJsonPrimitive -> runCatching { data.asString }.getOrDefault("")
            data.isJsonObject -> data.asJsonObject.str("id").ifBlank { data.asJsonObject.str("billId") }
            else -> ""
        }.trim()
        if (orderId.isEmpty()) throw OasisApiException("创建订单失败：未返回订单号")
        return orderId
    }

    fun initiatePayment(orderId: String, type: Int): String {
        val root = get("api/v1/trans/prepay/$type", mapOf("id" to orderId))
        val data = root.get("data")
        val payment = when {
            data == null || data.isJsonNull -> ""
            data.isJsonPrimitive -> runCatching { data.asString }.getOrDefault("")
            data.isJsonObject -> data.asJsonObject.str("payment")
                .ifBlank { data.asJsonObject.str("payInfo") }
                .ifBlank { data.asJsonObject.str("orderStr") }
            else -> ""
        }.trim()
        if (payment.isEmpty()) throw OasisApiException("发起支付失败：支付参数为空")
        return payment
    }

    fun initiateAlipayPayment(orderId: String): String = initiatePayment(orderId, 21)

    fun isOrderPaid(orderId: String): Boolean {
        val root = get("api/v1/bill/view-full", mapOf("id" to orderId))
        val data = root.obj("data")
        val bill = data?.obj("bill") ?: data
        return bill?.int("status", 0) == 3
    }

    fun exchangeScore(endpointId: String, score: Int): OasisScoreExchangeResult {
        if (endpointId.isBlank()) {
            return OasisScoreExchangeResult(false, false, "请选择兑换到的钱包")
        }
        if (score <= 0 || score % 100 != 0) {
            return OasisScoreExchangeResult(false, false, "兑换积分必须是 100 的正整数倍")
        }
        val body = JsonObject().apply {
            add("ep", JsonObject().apply { addProperty("id", endpointId) })
            addProperty("score", score)
            addProperty("type", 1)
        }
        val response = try {
            postJson("api/v1/acc/score/score-use", auth = true, body = body)
        } catch (error: OasisApiException) {
            return OasisScoreExchangeResult(false, false, error.message ?: "兑换失败")
        } catch (_: Exception) {
            return OasisScoreExchangeResult(
                success = false,
                pending = true,
                message = "兑换请求未完成，请先核对官方记录，勿重复兑换",
            )
        }
        val billId = response.obj("data")?.str("sn")?.trim().orEmpty()
        if (billId.isEmpty() || billId == "null") {
            return OasisScoreExchangeResult(
                success = false,
                pending = true,
                message = "兑换结果待确认，请先核对官方记录，勿重复兑换",
            )
        }
        val completed = try {
            exchangeCompletedOf(billId)
        } catch (_: Exception) {
            return OasisScoreExchangeResult(
                success = false,
                pending = true,
                message = "兑换已提交但账单查询失败，请核对官方记录",
                billId = billId,
            )
        }
        return when (completed) {
            true -> OasisScoreExchangeResult(true, false, "兑换已完成", billId)
            false -> OasisScoreExchangeResult(
                false,
                true,
                "兑换结果待确认，请先核对官方记录，勿重复兑换",
                billId,
            )
            null -> OasisScoreExchangeResult(
                false,
                true,
                "兑换账单不匹配，请核对官方记录后再操作",
                billId,
            )
        }
    }

    /** true=匹配且已完成；false=匹配但未完成；null=缺失或账单号不匹配。 */
    private fun exchangeCompletedOf(expectedBillId: String): Boolean? {
        val root = get("api/v1/bill/view-full", mapOf("id" to expectedBillId))
        val bill = root.obj("data")?.obj("bill") ?: return null
        if (bill.str("id") != expectedBillId) return null
        return bill.int("status", -1) == 3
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
