package com.daycal.app.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** 节日与倒数日是两个独立功能：节日是内置只读数据，不参与用户事件的增删改。 */
enum class FestivalCategory(val label: String) {
    TRADITIONAL("传统节日"),
    STATUTORY("法定节日"),
    INTERNATIONAL("国际与风俗")
}

sealed class FestivalRule {
    data class Fixed(val month: Int, val day: Int) : FestivalRule()
    data class Lunar(val lunarName: String) : FestivalRule()
    data class WeekRule(val month: Int, val week: Int, val dayOfWeek: DayOfWeek) : FestivalRule()
}

data class Festival(
    val id: String,
    val name: String,
    val emoji: String,
    val category: FestivalCategory,
    val description: String,
    val rule: FestivalRule
)

data class UpcomingFestival(
    val festival: Festival,
    val date: LocalDate,
    val daysLeft: Long
)

/** 农历节日的公历日期对照表，由农历推算预生成，覆盖 2025-2040 年。 */
object LunarFestivalTable {
    private val tables: Map<String, Map<Int, String>> = mapOf(
        "春节" to mapOf(2025 to "2025-01-29", 2026 to "2026-02-17", 2027 to "2027-02-06", 2028 to "2028-01-26", 2029 to "2029-02-13", 2030 to "2030-02-03", 2031 to "2031-01-23", 2032 to "2032-02-11", 2033 to "2033-01-31", 2034 to "2034-02-19", 2035 to "2035-02-08", 2036 to "2036-01-28", 2037 to "2037-02-15", 2038 to "2038-02-04", 2039 to "2039-01-24", 2040 to "2040-02-12"),
        "元宵节" to mapOf(2025 to "2025-02-12", 2026 to "2026-03-03", 2027 to "2027-02-20", 2028 to "2028-02-09", 2029 to "2029-02-27", 2030 to "2030-02-17", 2031 to "2031-02-06", 2032 to "2032-02-25", 2033 to "2033-02-14", 2034 to "2034-03-05", 2035 to "2035-02-22", 2036 to "2036-02-11", 2037 to "2037-03-01", 2038 to "2038-02-18", 2039 to "2039-02-07", 2040 to "2040-02-26"),
        "龙抬头" to mapOf(2025 to "2025-03-01", 2026 to "2026-03-20", 2027 to "2027-03-09", 2028 to "2028-02-26", 2029 to "2029-03-16", 2030 to "2030-03-05", 2031 to "2031-02-22", 2032 to "2032-03-13", 2033 to "2033-03-02", 2034 to "2034-03-21", 2035 to "2035-03-11", 2036 to "2036-02-28", 2037 to "2037-03-18", 2038 to "2038-03-07", 2039 to "2039-02-24", 2040 to "2040-03-14"),
        "端午节" to mapOf(2025 to "2025-05-31", 2026 to "2026-06-19", 2027 to "2027-06-09", 2028 to "2028-05-28", 2029 to "2029-06-16", 2030 to "2030-06-05", 2031 to "2031-06-24", 2032 to "2032-06-12", 2033 to "2033-06-01", 2034 to "2034-06-20", 2035 to "2035-06-10", 2036 to "2036-05-30", 2037 to "2037-06-18", 2038 to "2038-06-07", 2039 to "2039-05-27", 2040 to "2040-06-14"),
        "七夕节" to mapOf(2025 to "2025-08-29", 2026 to "2026-08-19", 2027 to "2027-08-08", 2028 to "2028-08-26", 2029 to "2029-08-16", 2030 to "2030-08-05", 2031 to "2031-08-24", 2032 to "2032-08-12", 2033 to "2033-08-01", 2034 to "2034-08-20", 2035 to "2035-08-10", 2036 to "2036-08-28", 2037 to "2037-08-17", 2038 to "2038-08-07", 2039 to "2039-08-26", 2040 to "2040-08-14"),
        "中元节" to mapOf(2025 to "2025-09-06", 2026 to "2026-08-27", 2027 to "2027-08-16", 2028 to "2028-09-03", 2029 to "2029-08-24", 2030 to "2030-08-13", 2031 to "2031-09-01", 2032 to "2032-08-20", 2033 to "2033-08-09", 2034 to "2034-08-28", 2035 to "2035-08-18", 2036 to "2036-09-05", 2037 to "2037-08-25", 2038 to "2038-08-15", 2039 to "2039-09-03", 2040 to "2040-08-22"),
        "中秋节" to mapOf(2025 to "2025-10-06", 2026 to "2026-09-25", 2027 to "2027-09-15", 2028 to "2028-10-03", 2029 to "2029-09-22", 2030 to "2030-09-12", 2031 to "2031-10-01", 2032 to "2032-09-19", 2033 to "2033-09-08", 2034 to "2034-09-27", 2035 to "2035-09-16", 2036 to "2036-10-04", 2037 to "2037-09-24", 2038 to "2038-09-13", 2039 to "2039-10-02", 2040 to "2040-09-20"),
        "重阳节" to mapOf(2025 to "2025-10-29", 2026 to "2026-10-18", 2027 to "2027-10-08", 2028 to "2028-10-26", 2029 to "2029-10-16", 2030 to "2030-10-05", 2031 to "2031-10-24", 2032 to "2032-10-12", 2033 to "2033-10-01", 2034 to "2034-10-20", 2035 to "2035-10-09", 2036 to "2036-10-27", 2037 to "2037-10-17", 2038 to "2038-10-07", 2039 to "2039-10-26", 2040 to "2040-10-14"),
        "腊八节" to mapOf(2025 to "2026-01-26", 2026 to "2027-01-15", 2027 to "2028-01-04", 2028 to "2029-01-22", 2029 to "2030-01-11", 2030 to "2031-01-01", 2031 to "2032-01-20", 2032 to "2033-01-08", 2033 to "2034-01-27", 2034 to "2035-01-16", 2035 to "2036-01-05", 2036 to "2037-01-23", 2037 to "2038-01-12", 2038 to "2039-01-02", 2039 to "2040-01-21", 2040 to "2041-01-10"),
        "小年" to mapOf(2025 to "2026-02-10", 2026 to "2027-01-30", 2027 to "2028-01-19", 2028 to "2029-02-06", 2029 to "2030-01-26", 2030 to "2031-01-16", 2031 to "2032-02-04", 2032 to "2033-01-23", 2033 to "2034-02-11", 2034 to "2035-01-31", 2035 to "2036-01-20", 2036 to "2037-02-07", 2037 to "2038-01-27", 2038 to "2039-01-17", 2039 to "2040-02-05", 2040 to "2041-01-25"),
        "除夕" to mapOf(2025 to "2026-02-16", 2026 to "2027-02-05", 2027 to "2028-01-25", 2028 to "2029-02-12", 2029 to "2030-02-02", 2030 to "2031-01-22", 2031 to "2032-02-10", 2032 to "2033-01-30", 2033 to "2034-02-18", 2034 to "2035-02-07", 2035 to "2036-01-27", 2036 to "2037-02-14", 2037 to "2038-02-03", 2038 to "2039-01-23", 2039 to "2040-02-11", 2040 to "2041-01-31"),
    )

    fun solarDate(name: String, lunarYear: Int): String? = tables[name]?.get(lunarYear)
}

object FestivalData {
    val all: List<Festival> = listOf(
        Festival("f_64519", "春节", "🎊", FestivalCategory.TRADITIONAL, "农历新年，万象更新", FestivalRule.Lunar("春节")),
        Festival("f_76506", "元宵节", "🏮", FestivalCategory.TRADITIONAL, "赏灯吃元宵", FestivalRule.Lunar("元宵节")),
        Festival("f_84159", "龙抬头", "🐉", FestivalCategory.TRADITIONAL, "二月二，春回大地", FestivalRule.Lunar("龙抬头")),
        Festival("f_59242", "端午节", "🍙", FestivalCategory.TRADITIONAL, "粽叶飘香，龙舟竞渡", FestivalRule.Lunar("端午节")),
        Festival("f_41490", "七夕节", "💕", FestivalCategory.TRADITIONAL, "牛郎织女相会", FestivalRule.Lunar("七夕节")),
        Festival("f_93961", "中元节", "🕯️", FestivalCategory.TRADITIONAL, "追思先人", FestivalRule.Lunar("中元节")),
        Festival("f_56882", "中秋节", "🌕", FestivalCategory.TRADITIONAL, "月圆人团圆", FestivalRule.Lunar("中秋节")),
        Festival("f_79873", "重阳节", "🍂", FestivalCategory.TRADITIONAL, "登高赏菊，敬老", FestivalRule.Lunar("重阳节")),
        Festival("f_17250", "腊八节", "🥣", FestivalCategory.TRADITIONAL, "腊八粥暖岁寒", FestivalRule.Lunar("腊八节")),
        Festival("f_86403", "小年", "🧹", FestivalCategory.TRADITIONAL, "祭灶扫尘，年味渐浓", FestivalRule.Lunar("小年")),
        Festival("f_66121", "除夕", "🎆", FestivalCategory.TRADITIONAL, "辞旧迎新，守岁团圆", FestivalRule.Lunar("除夕")),
        Festival("f_16542", "元旦", "🎉", FestivalCategory.STATUTORY, "新的一年开始", FestivalRule.Fixed(1, 1)),
        Festival("f_84907", "妇女节", "🌷", FestivalCategory.STATUTORY, "致敬女性力量", FestivalRule.Fixed(3, 8)),
        Festival("f_14849", "植树节", "🌱", FestivalCategory.STATUTORY, "播种绿色", FestivalRule.Fixed(3, 12)),
        Festival("f_22009", "劳动节", "🛠️", FestivalCategory.STATUTORY, "致敬劳动者", FestivalRule.Fixed(5, 1)),
        Festival("f_12711", "青年节", "🎓", FestivalCategory.STATUTORY, "青春正当时", FestivalRule.Fixed(5, 4)),
        Festival("f_50131", "儿童节", "🧸", FestivalCategory.STATUTORY, "童心未泯", FestivalRule.Fixed(6, 1)),
        Festival("f_24516", "建党节", "🚩", FestivalCategory.STATUTORY, "七月流火", FestivalRule.Fixed(7, 1)),
        Festival("f_34524", "建军节", "🎖️", FestivalCategory.STATUTORY, "铁血荣光", FestivalRule.Fixed(8, 1)),
        Festival("f_19494", "教师节", "🍎", FestivalCategory.STATUTORY, "感念师恩", FestivalRule.Fixed(9, 10)),
        Festival("f_14176", "国庆节", "🇨🇳", FestivalCategory.STATUTORY, "举国同庆", FestivalRule.Fixed(10, 1)),
        Festival("f_37308", "情人节", "💝", FestivalCategory.INTERNATIONAL, "浪漫的日子", FestivalRule.Fixed(2, 14)),
        Festival("f_69544", "愚人节", "🤡", FestivalCategory.INTERNATIONAL, "轻松玩笑", FestivalRule.Fixed(4, 1)),
        Festival("f_60176", "世界地球日", "🌏", FestivalCategory.INTERNATIONAL, "珍爱地球", FestivalRule.Fixed(4, 22)),
        Festival("f_85219", "世界读书日", "📚", FestivalCategory.INTERNATIONAL, "开卷有益", FestivalRule.Fixed(4, 23)),
        Festival("f_26583", "国际护士节", "🩺", FestivalCategory.INTERNATIONAL, "白衣天使", FestivalRule.Fixed(5, 12)),
        Festival("f_68094", "世界环境日", "🌍", FestivalCategory.INTERNATIONAL, "守护环境", FestivalRule.Fixed(6, 5)),
        Festival("f_50871", "程序员节", "💻", FestivalCategory.INTERNATIONAL, "代码改变世界", FestivalRule.Fixed(10, 24)),
        Festival("f_16167", "万圣节", "🎃", FestivalCategory.INTERNATIONAL, "不给糖就捣蛋", FestivalRule.Fixed(10, 31)),
        Festival("f_38363", "中国记者节", "📰", FestivalCategory.INTERNATIONAL, "记录时代", FestivalRule.Fixed(11, 8)),
        Festival("f_33822", "消防宣传日", "🚒", FestivalCategory.INTERNATIONAL, "防患于未然", FestivalRule.Fixed(11, 9)),
        Festival("f_85826", "双十一", "🛒", FestivalCategory.INTERNATIONAL, "购物狂欢", FestivalRule.Fixed(11, 11)),
        Festival("f_81891", "世界艾滋病日", "🎗️", FestivalCategory.INTERNATIONAL, "关爱与健康", FestivalRule.Fixed(12, 1)),
        Festival("f_58094", "平安夜", "🕯️", FestivalCategory.INTERNATIONAL, "静候钟声", FestivalRule.Fixed(12, 24)),
        Festival("f_33419", "圣诞节", "🎄", FestivalCategory.INTERNATIONAL, "铃儿响叮当", FestivalRule.Fixed(12, 25)),
        Festival("f_55864", "母亲节", "💐", FestivalCategory.INTERNATIONAL, "感恩母爱", FestivalRule.WeekRule(5, 2, DayOfWeek.SUNDAY)),
        Festival("f_52695", "父亲节", "👔", FestivalCategory.INTERNATIONAL, "父爱如山", FestivalRule.WeekRule(6, 3, DayOfWeek.SUNDAY)),
        Festival("f_62171", "感恩节", "🦃", FestivalCategory.INTERNATIONAL, "心怀感恩", FestivalRule.WeekRule(11, 4, DayOfWeek.THURSDAY)),
    )

    /** 该节日从今天起下一次发生的公历日期。 */
    fun nextOccurrence(festival: Festival, today: LocalDate = LocalDate.now()): LocalDate? =
        when (val rule = festival.rule) {
            is FestivalRule.Fixed -> firstFrom(today) { year ->
                LocalDate.of(year, rule.month, rule.day)
            }
            is FestivalRule.WeekRule -> firstFrom(today) { year ->
                LocalDate.of(year, rule.month, 1)
                    .with(TemporalAdjusters.firstInMonth(rule.dayOfWeek))
                    .plusWeeks((rule.week - 1).toLong())
            }
            is FestivalRule.Lunar ->
                (today.year - 1..today.year + 2)
                    .mapNotNull { year ->
                        LunarFestivalTable.solarDate(rule.lunarName, year)
                            ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                    }
                    .filter { !it.isBefore(today) }
                    .minOrNull()
        }

    /** 全部节日按距离今天由近到远排列。 */
    fun upcoming(today: LocalDate = LocalDate.now()): List<UpcomingFestival> =
        all.mapNotNull { festival ->
            nextOccurrence(festival, today)?.let { date ->
                UpcomingFestival(festival, date, java.time.temporal.ChronoUnit.DAYS.between(today, date))
            }
        }.sortedBy { it.daysLeft }

    private fun firstFrom(today: LocalDate, build: (Int) -> LocalDate): LocalDate? =
        (today.year..today.year + 2)
            .mapNotNull { year -> runCatching { build(year) }.getOrNull() }
            .filter { !it.isBefore(today) }
            .minOrNull()
}
