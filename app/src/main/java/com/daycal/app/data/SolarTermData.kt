package com.daycal.app.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/** 四季分组，用于节气页的筛选。 */
enum class Season(val label: String, val hint: String) {
    SPRING("春", "东风解冻 · 万物萌发"),
    SUMMER("夏", "蝉鸣稻长 · 暑气渐盛"),
    AUTUMN("秋", "白露为霜 · 五谷丰登"),
    WINTER("冬", "水始冰 · 万物收藏")
}

/** 每个节气插画的绘制主题，UI 层据此画出不同的矢量图案。 */
enum class TermArt {
    SPROUT, RAIN, THUNDER, SUN, FLOWER, WHEAT, HEAT, LEAF,
    WIND, DEW, MOON, FROST, CLOUD, SNOW
}

/**
 * 二十四节气的内置资料。
 * 公历日期采用常年近似值（与真实交节时刻最多相差 1 天），用于展示与"最近节气"计算，
 * 不作为天文历法精确数据使用。
 */
data class SolarTerm(
    val index: Int,
    val name: String,
    val pinyin: String,
    val season: Season,
    val month: Int,
    val day: Int,
    val emoji: String,
    val summary: String,
    val phenology: String,
    val custom: String,
    val poem: String,
    val art: TermArt,
    val colorA: Long,
    val colorB: Long
) {
    val approxDateLabel: String get() = "${month}月${day}日前后"
}

/** 某个节气在最近一次/下一次出现的公历日期。 */
data class TermOccurrence(
    val term: SolarTerm,
    val date: LocalDate,
    val daysFromToday: Long
) {
    val isPast: Boolean get() = daysFromToday < 0
    val distanceText: String
        get() = when {
            daysFromToday == 0L -> "就是今天"
            daysFromToday > 0 -> "还有 $daysFromToday 天"
            else -> "已过去 ${-daysFromToday} 天"
        }
}

object SolarTermData {

    val all: List<SolarTerm> = listOf(
        SolarTerm(0, "立春", "lì chūn", Season.SPRING, 2, 4, "🌱",
            "二十四节气之首，东风送暖，蛰虫渐醒，万物开始复苏。",
            "东风解冻 · 蛰虫始振 · 鱼陟负冰", "咬春、鞭春牛、吃春饼", "一年之计在于春",
            TermArt.SPROUT, 0xFFA8E6A1L, 0xFF43A047L),
        SolarTerm(1, "雨水", "yǔ shuǐ", Season.SPRING, 2, 19, "🌧️",
            "冰雪消融，降水渐多，草木随细雨萌动。",
            "獭祭鱼 · 候雁北 · 草木萌动", "回娘屋、拉保保、占稻色", "天街小雨润如酥，草色遥看近却无",
            TermArt.RAIN, 0xFFB3E5FCL, 0xFF29B6F6L),
        SolarTerm(2, "惊蛰", "jīng zhé", Season.SPRING, 3, 5, "⛈️",
            "春雷始鸣，惊醒蛰伏的虫兽，桃花初绽。",
            "桃始华 · 仓庚鸣 · 鹰化为鸠", "吃梨、炒虫、蒙鼓皮", "微雨众卉新，一雷惊蛰始",
            TermArt.THUNDER, 0xFFC8E6C9L, 0xFF4CAF50L),
        SolarTerm(3, "春分", "chūn fēn", Season.SPRING, 3, 20, "🌤️",
            "昼夜等长，春色过半，燕子南来，农事渐忙。",
            "玄鸟至 · 雷乃发声 · 始电", "竖蛋、放风筝、吃春菜", "仲春初四日，春色正中分",
            TermArt.SUN, 0xFFB9F6CAL, 0xFF26A69AL),
        SolarTerm(4, "清明", "qīng míng", Season.SPRING, 4, 5, "🌸",
            "气清景明，万物皆显，既是节气也是传统祭扫之日。",
            "桐始华 · 田鼠化为鴽 · 虹始见", "扫墓祭祖、踏青、插柳", "清明时节雨纷纷，路上行人欲断魂",
            TermArt.FLOWER, 0xFFC5E1A5L, 0xFF7CB342L),
        SolarTerm(5, "谷雨", "gǔ yǔ", Season.SPRING, 4, 20, "🌾",
            "雨生百谷，春季最后一个节气，秧苗初插、作物新种。",
            "萍始生 · 鸣鸠拂其羽 · 戴胜降于桑", "采谷雨茶、赏牡丹、走谷雨", "谷雨如丝复似尘，煮瓶浮蜡正尝新",
            TermArt.RAIN, 0xFFAED581L, 0xFF689F38L),

        SolarTerm(6, "立夏", "lì xià", Season.SUMMER, 5, 5, "☀️",
            "夏季开始，气温回升，雷雨增多，万物进入旺季生长。",
            "蝼蝈鸣 · 蚯蚓出 · 王瓜生", "称人、斗蛋、尝新", "绿树阴浓夏日长，楼台倒影入池塘",
            TermArt.SUN, 0xFFFFF59DL, 0xFFFFB300L),
        SolarTerm(7, "小满", "xiǎo mǎn", Season.SUMMER, 5, 21, "🌾",
            "麦粒渐满而未熟，夏熟作物籽粒开始饱盈。",
            "苦菜秀 · 靡草死 · 麦秋至", "祭车神、食苦菜、抢水", "小满不满，芒种不管",
            TermArt.WHEAT, 0xFFFFE082L, 0xFFFFA000L),
        SolarTerm(8, "芒种", "máng zhòng", Season.SUMMER, 6, 6, "🌾",
            "有芒之谷可种，是夏收夏种最忙的时节。",
            "螳螂生 · 鵙始鸣 · 反舌无声", "送花神、安苗、煮梅", "时雨及芒种，四野皆插秧",
            TermArt.WHEAT, 0xFFFFCC80L, 0xFFFB8C00L),
        SolarTerm(9, "夏至", "xià zhì", Season.SUMMER, 6, 21, "🌞",
            "北半球白昼最长、日影最短，阳气至极，阴气始生。",
            "鹿角解 · 蜩始鸣 · 半夏生", "吃面、祭地、消夏避伏", "昼晷已云极，宵漏自此长",
            TermArt.SUN, 0xFFFFAB91L, 0xFFFF7043L),
        SolarTerm(10, "小暑", "xiǎo shǔ", Season.SUMMER, 7, 7, "🔥",
            "暑气渐升但尚未至极，温风至，蟋蟀避暑居宇下。",
            "温风至 · 蟋蟀居宇 · 鹰始鸷", "食新、晒书、吃藕", "倏忽温风至，因循小暑来",
            TermArt.HEAT, 0xFFFF8A65L, 0xFFF4511EL),
        SolarTerm(11, "大暑", "dà shǔ", Season.SUMMER, 7, 23, "🔥",
            "一年中最热的时段，湿热交蒸，雷雨频繁。",
            "腐草为萤 · 土润溽暑 · 大雨时行", "饮伏茶、晒伏姜、烧伏香", "赤日几时过，清风无处寻",
            TermArt.HEAT, 0xFFFF7043L, 0xFFD84315L),

        SolarTerm(12, "立秋", "lì qiū", Season.AUTUMN, 8, 7, "🍂",
            "秋季之始，凉风渐至，梧桐一叶而天下知秋。",
            "凉风至 · 白露降 · 寒蝉鸣", "贴秋膘、啃秋、晒秋", "乳鸦啼散玉屏空，一枕新凉一扇风",
            TermArt.LEAF, 0xFFFFE0B2L, 0xFFFF9800L),
        SolarTerm(13, "处暑", "chǔ shǔ", Season.AUTUMN, 8, 23, "🍃",
            "暑气至此而止，天气由热转凉，秋收陆续开始。",
            "鹰乃祭鸟 · 天地始肃 · 禾乃登", "开渔节、放河灯、吃鸭", "离离暑云散，袅袅凉风起",
            TermArt.WIND, 0xFFFFCCBCL, 0xFFFF8A65L),
        SolarTerm(14, "白露", "bái lù", Season.AUTUMN, 9, 7, "💧",
            "昼夜温差加大，水汽在草木上凝成露珠，鸿雁南飞。",
            "鸿雁来 · 玄鸟归 · 群鸟养羞", "收清露、饮白露茶、吃龙眼", "蒹葭苍苍，白露为霜",
            TermArt.DEW, 0xFFE1F5FEL, 0xFF4DD0E1L),
        SolarTerm(15, "秋分", "qiū fēn", Season.AUTUMN, 9, 23, "🌕",
            "昼夜再度等长，秋色过半，雷声渐收，蟹肥菊黄。",
            "雷始收声 · 蛰虫坯户 · 水始涸", "祭月、竖蛋、吃秋菜", "金气秋分，风清露冷秋期半",
            TermArt.MOON, 0xFFFFE082L, 0xFFFFB74DL),
        SolarTerm(16, "寒露", "hán lù", Season.AUTUMN, 10, 8, "💧",
            "露气寒冷将凝为霜，菊花盛放，深秋已至。",
            "鸿雁来宾 · 雀入大水为蛤 · 菊有黄华", "登高、赏菊、饮菊花酒", "袅袅凉风动，凄凄寒露零",
            TermArt.DEW, 0xFFB3E5FCL, 0xFF00ACC1L),
        SolarTerm(17, "霜降", "shuāng jiàng", Season.AUTUMN, 10, 23, "❄️",
            "秋季最后一个节气，初霜出现，草木黄落，层林尽染。",
            "豺乃祭兽 · 草木黄落 · 蛰虫咸俯", "赏红叶、吃柿子、进补", "霜降水返壑，风落木归山",
            TermArt.FROST, 0xFFFFCDD2L, 0xFFE57373L),

        SolarTerm(18, "立冬", "lì dōng", Season.WINTER, 11, 7, "☁️",
            "冬季开始，水始冰、地始冻，万物进入休藏。",
            "水始冰 · 地始冻 · 雉入大水为蜃", "补冬、吃饺子、贺冬", "细雨生寒未有霜，庭前木叶半青黄",
            TermArt.CLOUD, 0xFFBBDEFBL, 0xFF1976D2L),
        SolarTerm(19, "小雪", "xiǎo xuě", Season.WINTER, 11, 22, "🌨️",
            "气温下降，降水由雨转雪，雪量尚小，天地渐闭塞。",
            "虹藏不见 · 天气上升地气下降 · 闭塞成冬", "腌腊肉、晒鱼干、吃糍粑", "小雪雪满天，来年必丰年",
            TermArt.SNOW, 0xFFE1F5FEL, 0xFF64B5F6L),
        SolarTerm(20, "大雪", "dà xuě", Season.WINTER, 12, 7, "❄️",
            "雪量渐大、积雪渐深，仲冬时节正式到来。",
            "鹖鴠不鸣 · 虎始交 · 荔挺出", "腌肉、观封河、进补", "千山鸟飞绝，万径人踪灭",
            TermArt.SNOW, 0xFFE3F2FDL, 0xFF42A5F5L),
        SolarTerm(21, "冬至", "dōng zhì", Season.WINTER, 12, 21, "🌙",
            "白昼最短、黑夜最长，数九寒天自此开始，阳气初生。",
            "蚯蚓结 · 麋角解 · 水泉动", "吃饺子/汤圆、数九、祭祖", "天时人事日相催，冬至阳生春又来",
            TermArt.MOON, 0xFFC5CAE9L, 0xFF3F51B5L),
        SolarTerm(22, "小寒", "xiǎo hán", Season.WINTER, 1, 5, "🧊",
            "冷气积久而寒，尚未至极，雁北乡、鹊始巢。",
            "雁北乡 · 鹊始巢 · 雉始雊", "吃菜饭、腊祭、探梅", "小寒连大吕，欢鹊垒新巢",
            TermArt.FROST, 0xFFB3E5FCL, 0xFF0288D1L),
        SolarTerm(23, "大寒", "dà hán", Season.WINTER, 1, 20, "⛄",
            "二十四节气之末，岁寒至极，除旧饰新迎接新一轮轮回。",
            "鸡始乳 · 征鸟厉疾 · 水泽腹坚", "除旧饰新、尾牙祭、吃糯米饭", "旧雪未及消，新雪又拥户",
            TermArt.SNOW, 0xFFD1C4E9L, 0xFF5E35B1L)
    )

    /**
     * 为每个节气找到离 [today] 最近的一次出现（今年、去年、明年中取绝对天数差最小者），
     * 并按节气顺序返回 24 条。
     */
    fun occurrences(today: LocalDate = LocalDate.now()): List<TermOccurrence> =
        all.map { term ->
            val best = (today.year - 1..today.year + 1)
                .mapNotNull { year -> runCatching { LocalDate.of(year, term.month, term.day) }.getOrNull() }
                .minWithOrNull(
                    compareBy<LocalDate> { abs(ChronoUnit.DAYS.between(today, it)) }
                        .thenBy { if (!it.isBefore(today)) 0 else 1 }
                )!!
            TermOccurrence(term, best, ChronoUnit.DAYS.between(today, best))
        }

    /** 离当前日期最近的那个节气；距离相同时优先尚未到来的一个。 */
    fun nearest(today: LocalDate = LocalDate.now()): TermOccurrence =
        occurrences(today).minWithOrNull(
            compareBy<TermOccurrence> { abs(it.daysFromToday) }
                .thenBy { if (it.daysFromToday >= 0) 0 else 1 }
        )!!

    /** 下一个尚未到来的节气。 */
    fun next(today: LocalDate = LocalDate.now()): TermOccurrence? =
        occurrences(today).filter { it.daysFromToday >= 0 }.minByOrNull { it.daysFromToday }

    const val SONG = "春雨惊春清谷天，夏满芒夏暑相连。\n" +
        "秋处露秋寒霜降，冬雪雪冬小大寒。\n" +
        "每月两节不变更，最多相差一两天。\n" +
        "上半年来六廿一，下半年是八廿三。"
}
