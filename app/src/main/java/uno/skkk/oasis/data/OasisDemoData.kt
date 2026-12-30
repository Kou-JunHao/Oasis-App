package uno.skkk.oasis.data

/** 仅用于 README 截图等演示场景的虚构数据，不包含任何真实账号信息。 */
object OasisDemoData {
    private val user = OasisUser(
        id = "demo-uid-0001",
        name = "Demo 同学",
        phone = "138****8000",
        avatar = "",
        useScore = 0,
        payPwd = "N",
    )

    private val devices = listOf(
        OasisDevice(
            id = "demo-device-0001",
            name = "3楼直饮水机",
            address = "图书馆 3 楼东侧",
            online = true,
            running = false,
            geneStatus = 1,
        ),
        OasisDevice(
            id = "demo-device-0002",
            name = "教学楼4楼开水房",
            address = "教学楼 4 楼",
            online = true,
            running = true,
            geneStatus = 1,
        ),
        OasisDevice(
            id = "demo-device-0003",
            name = "1号宿舍楼2楼开水机",
            address = "1 号宿舍楼 2 楼",
            online = true,
            running = false,
            geneStatus = 1,
        ),
        OasisDevice(
            id = "demo-device-0004",
            name = "体育馆直饮水机",
            address = "体育馆 1 楼",
            online = false,
            running = false,
            geneStatus = 1,
        ),
    )

    private val groups = listOf(
        OasisDeviceGroup(id = "default", name = "未分组", sortOrder = 0, isDefault = true),
        OasisDeviceGroup(id = "study", name = "教学区", sortOrder = 1),
        OasisDeviceGroup(id = "dorm", name = "生活区", sortOrder = 2),
    )

    private val wallets = listOf(
        OasisWallet(
            id = "demo-wallet-1",
            name = "校园水卡",
            endpointId = "demo-ep-1",
            total = 42.5,
            cash = 30.0,
            gift = 12.5,
        ),
        OasisWallet(
            id = "demo-wallet-2",
            name = "宿舍水卡",
            endpointId = "demo-ep-2",
            total = 8.8,
            cash = 8.8,
            gift = 0.0,
        ),
    )

    private val missions = listOf(
        ScoreMission(
            refId = "1705776998",
            name = "观看视频，领取积分",
            score = 30,
            limit = 5,
            desc = "每完成一个任务，得30积分",
            apply = listOf(8),
        ),
        ScoreMission(
            refId = "popsreen",
            name = "观看广告，获取积分",
            score = 10,
            limit = 3,
            desc = "每完成一个任务，得10积分",
            apply = listOf(8),
        ),
        ScoreMission(
            refId = "yuyuetui_2",
            name = "看资讯，领积分",
            score = 0,
            limit = 1,
            desc = "打开页面完成任务",
            url = "yyz.nwiztech.com/#/redirect?detail=news",
            apply = listOf(8),
        ),
        ScoreMission(
            refId = "mm_yuanwei",
            name = "玩赚广告，赚取积分",
            score = 0,
            limit = 1,
            desc = "前往官方 App 完成",
            apply = listOf(9),
        ),
    )

    private val score = OasisScore(
        validScore = 128,
        totalScore = 1028,
        missions = missions,
        dailyAdId = "demo-daily",
        dailyBaseScore = 10,
        weekMask = 0b1111111,
        limits = mapOf("1705776998" to 1, "popsreen" to 1),
    )

    private val orders = listOf(
        OasisOrder(
            id = "demo-order-1",
            message = "图书馆3楼直饮水消费",
            payment = 1.2,
            ctime = 1_798_617_305_000L,
            status = 3,
            category = 6,
            type = 21,
            direction = 1,
            endpointName = "教学区水站",
            deviceName = "3楼直饮水机",
        ),
        OasisOrder(
            id = "demo-order-2",
            message = "校园水卡充值",
            payment = 20.0,
            ctime = 1_798_614_233_000L,
            status = 3,
            category = 1,
            type = 11,
            direction = 1,
            endpointName = "校园水站",
        ),
        OasisOrder(
            id = "demo-order-3",
            message = "积分兑换充值商品",
            payment = 0.0,
            ctime = 1_798_576_764_000L,
            status = 3,
            category = 1,
            type = 91,
            direction = 1,
        ),
    )

    fun uiState(): OasisUiState = OasisUiState(
        tokenPresent = true,
        user = user,
        devices = devices,
        score = score,
        wallet = wallets.first(),
        wallets = wallets,
        orders = OasisOrderPolicy.sortedNewestFirst(orders),
        ordersTotal = orders.size,
        autoCheckUpdate = true,
        deviceGroups = groups,
        deviceGroupMap = mapOf(
            "demo-device-0001" to "study",
            "demo-device-0002" to "study",
            "demo-device-0003" to "dorm",
            "demo-device-0004" to "dorm",
        ),
        deviceNotes = mapOf("demo-device-0001" to "图书馆"),
        pinnedDeviceIds = listOf("demo-device-0001"),
        activeGroupId = "all",
    )
}
