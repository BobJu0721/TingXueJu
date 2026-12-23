package com.aichat.app.launcher

import androidx.annotation.DrawableRes
import com.aichat.app.R
import com.aichat.app.data.AppLanguage
import com.aichat.app.pick

/**
 * Metadata for one launcher icon entry backed by a dedicated `<activity-alias>`.
 *
 * Notice that icon ID `xuejian` ("雪見燈") intentionally shares a string with theme ID
 * `xuejian` ("雪箋") to prove the two preferences stay isolated in separate types and keys.
 */
data class LauncherIconSpec(
    val id: String,
    val aliasSuffix: String,
    @DrawableRes val iconRes: Int,
    @DrawableRes val backgroundRes: Int?,
    @DrawableRes val foregroundRes: Int?,
    val labelTraditional: String,
    val labelSimplified: String,
    val isDefault: Boolean = false,
) {
    /** Relative alias name declared in AndroidManifest.xml (e.g. `.launcher.Original`). */
    val relativeClassName: String = ".launcher.$aliasSuffix"

    fun fullClassName(packageName: String): String = "$packageName$relativeClassName"

    fun label(language: AppLanguage): String = language.pick(labelTraditional, labelSimplified)
}

object LauncherIconCatalog {
    const val ORIGINAL_ID = "original"

    val all: List<LauncherIconSpec> = listOf(
        LauncherIconSpec(
            id = ORIGINAL_ID,
            aliasSuffix = "Original",
            iconRes = R.drawable.ic_launcher,
            backgroundRes = null,
            foregroundRes = null,
            labelTraditional = "原版",
            labelSimplified = "原版",
            isDefault = true,
        ),
        LauncherIconSpec(
            id = "xueyan",
            aliasSuffix = "Xueyan",
            iconRes = R.drawable.ic_launcher_xueyan,
            backgroundRes = R.drawable.ic_launcher_xueyan_background,
            foregroundRes = R.drawable.ic_launcher_xueyan_foreground,
            labelTraditional = "雪簷",
            labelSimplified = "雪檐",
        ),
        LauncherIconSpec(
            id = "xuezi",
            aliasSuffix = "Xuezi",
            iconRes = R.drawable.ic_launcher_xuezi,
            backgroundRes = R.drawable.ic_launcher_xuezi_background,
            foregroundRes = R.drawable.ic_launcher_xuezi_foreground,
            labelTraditional = "雪字",
            labelSimplified = "雪字",
        ),
        LauncherIconSpec(
            id = "baihu",
            aliasSuffix = "Baihu",
            iconRes = R.drawable.ic_launcher_baihu,
            backgroundRes = R.drawable.ic_launcher_baihu_background,
            foregroundRes = R.drawable.ic_launcher_baihu_foreground,
            labelTraditional = "白狐",
            labelSimplified = "白狐",
        ),
        LauncherIconSpec(
            id = "fengling",
            aliasSuffix = "Fengling",
            iconRes = R.drawable.ic_launcher_fengling,
            backgroundRes = R.drawable.ic_launcher_fengling_background,
            foregroundRes = R.drawable.ic_launcher_fengling_foreground,
            labelTraditional = "風鈴",
            labelSimplified = "风铃",
        ),
        LauncherIconSpec(
            id = "xuejian",
            aliasSuffix = "Xuejian",
            iconRes = R.drawable.ic_launcher_xuejian,
            backgroundRes = R.drawable.ic_launcher_xuejian_background,
            foregroundRes = R.drawable.ic_launcher_xuejian_foreground,
            labelTraditional = "雪見燈",
            labelSimplified = "雪见灯",
        ),
        LauncherIconSpec(
            id = "yegui",
            aliasSuffix = "Yegui",
            iconRes = R.drawable.ic_launcher_yegui,
            backgroundRes = R.drawable.ic_launcher_yegui_background,
            foregroundRes = R.drawable.ic_launcher_yegui_foreground,
            labelTraditional = "夜歸",
            labelSimplified = "夜归",
        ),
        LauncherIconSpec(
            id = "yuechuang",
            aliasSuffix = "Yuechuang",
            iconRes = R.drawable.ic_launcher_yuechuang,
            backgroundRes = R.drawable.ic_launcher_yuechuang_background,
            foregroundRes = R.drawable.ic_launcher_yuechuang_foreground,
            labelTraditional = "月窗",
            labelSimplified = "月窗",
        ),
        LauncherIconSpec(
            id = "xuejing",
            aliasSuffix = "Xuejing",
            iconRes = R.drawable.ic_launcher_xuejing,
            backgroundRes = R.drawable.ic_launcher_xuejing_background,
            foregroundRes = R.drawable.ic_launcher_xuejing_foreground,
            labelTraditional = "雪徑",
            labelSimplified = "雪径",
        ),
        LauncherIconSpec(
            id = "shuyan",
            aliasSuffix = "Shuyan",
            iconRes = R.drawable.ic_launcher_shuyan,
            backgroundRes = R.drawable.ic_launcher_shuyan_background,
            foregroundRes = R.drawable.ic_launcher_shuyan_foreground,
            labelTraditional = "書簷",
            labelSimplified = "书檐",
        ),
        LauncherIconSpec(
            id = "xueqiu",
            aliasSuffix = "Xueqiu",
            iconRes = R.drawable.ic_launcher_xueqiu,
            backgroundRes = R.drawable.ic_launcher_xueqiu_background,
            foregroundRes = R.drawable.ic_launcher_xueqiu_foreground,
            labelTraditional = "雪球",
            labelSimplified = "雪球",
        ),
        LauncherIconSpec(
            id = "liuchu",
            aliasSuffix = "Liuchu",
            iconRes = R.drawable.ic_launcher_liuchu,
            backgroundRes = R.drawable.ic_launcher_liuchu_background,
            foregroundRes = R.drawable.ic_launcher_liuchu_foreground,
            labelTraditional = "六出",
            labelSimplified = "六出",
        ),
        LauncherIconSpec(
            id = "zhisan",
            aliasSuffix = "Zhisan",
            iconRes = R.drawable.ic_launcher_zhisan,
            backgroundRes = R.drawable.ic_launcher_zhisan_background,
            foregroundRes = R.drawable.ic_launcher_zhisan_foreground,
            labelTraditional = "紙傘",
            labelSimplified = "纸伞",
        ),
        LauncherIconSpec(
            id = "xuetu",
            aliasSuffix = "Xuetu",
            iconRes = R.drawable.ic_launcher_xuetu,
            backgroundRes = R.drawable.ic_launcher_xuetu_background,
            foregroundRes = R.drawable.ic_launcher_xuetu_foreground,
            labelTraditional = "雪兔",
            labelSimplified = "雪兔",
        ),
        LauncherIconSpec(
            id = "shengwu",
            aliasSuffix = "Shengwu",
            iconRes = R.drawable.ic_launcher_shengwu,
            backgroundRes = R.drawable.ic_launcher_shengwu_background,
            foregroundRes = R.drawable.ic_launcher_shengwu_foreground,
            labelTraditional = "聲屋",
            labelSimplified = "声屋",
        ),
        LauncherIconSpec(
            id = "yin",
            aliasSuffix = "Yin",
            iconRes = R.drawable.ic_launcher_yin,
            backgroundRes = R.drawable.ic_launcher_yin_background,
            foregroundRes = R.drawable.ic_launcher_yin_foreground,
            labelTraditional = "聽雪居印",
            labelSimplified = "听雪居印",
        ),
    )

    private val byId: Map<String, LauncherIconSpec> = all.associateBy { it.id }

    val original: LauncherIconSpec get() = byId.getValue(ORIGINAL_ID)

    fun findById(id: String?): LauncherIconSpec? = id?.trim()?.lowercase()?.let(byId::get)

    fun resolveOrOriginal(id: String?): LauncherIconSpec = findById(id) ?: original
}
