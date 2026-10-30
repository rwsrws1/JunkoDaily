package com.junko.junkodaily.core.designsystem.property

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.junko.junkodaily.core.designsystem.R

enum class PresetImageCategory(
    @StringRes val labelResId: Int
) {
    DAILY(R.string.preset_image_category_daily),
    SPORT(R.string.preset_image_category_sport)
}

enum class PresetImage(
    val resName: String,
    @DrawableRes val resId: Int,
    @StringRes val nameResId: Int,
    val category: PresetImageCategory
) {
    BRUSH("brush", R.drawable.brush, R.string.preset_image_brush, PresetImageCategory.DAILY),
    BICYCLE("bicycle", R.drawable.bicycle, R.string.preset_image_bicycle, PresetImageCategory.SPORT),
    RUN("run", R.drawable.run, R.string.preset_image_run, PresetImageCategory.SPORT),
    WORK("work", R.drawable.work, R.string.preset_image_work, PresetImageCategory.DAILY),
    BEDMAKING("bedmaking", R.drawable.bedmaking, R.string.preset_image_bedmaking, PresetImageCategory.DAILY),
    CAT("cat", R.drawable.cat, R.string.preset_image_cat, PresetImageCategory.DAILY),
    CHARGE("charge", R.drawable.charge, R.string.preset_image_charge, PresetImageCategory.DAILY),
    CLEAN("clean", R.drawable.clean, R.string.preset_image_clean, PresetImageCategory.DAILY),
    COOK("cook", R.drawable.cook, R.string.preset_image_cook, PresetImageCategory.DAILY),
    DANCE("dance", R.drawable.dance, R.string.preset_image_dance, PresetImageCategory.SPORT),
    DRINK("drink", R.drawable.drink, R.string.preset_image_drink, PresetImageCategory.DAILY),
    EARLY("early", R.drawable.early, R.string.preset_image_early, PresetImageCategory.DAILY),
    FITNESS("fitness", R.drawable.fitness, R.string.preset_image_fitness, PresetImageCategory.SPORT),
    FRUIT("fruit", R.drawable.fruit, R.string.preset_image_fruit, PresetImageCategory.DAILY),
    MAKEUP("makeup", R.drawable.makeup, R.string.preset_image_makeup, PresetImageCategory.DAILY),
    MEDITATION("mediation", R.drawable.mediataion, R.string.preset_image_mediataion, PresetImageCategory.DAILY),
    NEATEN("neaten", R.drawable.neaten, R.string.preset_image_neaten, PresetImageCategory.DAILY),
    PHOTOGRAPH("photograph", R.drawable.photograph, R.string.preset_image_photograph, PresetImageCategory.DAILY),
    SKATE("skate", R.drawable.skate, R.string.preset_image_skate, PresetImageCategory.SPORT),
    SKIPPING("skipping", R.drawable.skipping, R.string.preset_image_skipping, PresetImageCategory.SPORT),
    SHIT("shit", R.drawable.shit, R.string.preset_image_shit, PresetImageCategory.DAILY),
    SLEEP("sleep", R.drawable.sleep, R.string.preset_image_sleep, PresetImageCategory.DAILY),
    STUDY("study", R.drawable.study, R.string.preset_image_study, PresetImageCategory.DAILY),
    VEGETABLES("vegetables", R.drawable.vegetables, R.string.preset_image_vegetables, PresetImageCategory.DAILY),
    WALK("walk", R.drawable.walk, R.string.preset_image_walk, PresetImageCategory.DAILY),
    WASH("wash", R.drawable.wash, R.string.preset_image_wash, PresetImageCategory.DAILY),
    YOGA("yoga", R.drawable.yoga, R.string.preset_image_yoga, PresetImageCategory.SPORT),
    BADMINTON("badminton", R.drawable.badminton, R.string.preset_image_badminton, PresetImageCategory.SPORT),
    GAMING("gaming", R.drawable.gaming, R.string.preset_image_gaming, PresetImageCategory.DAILY),
    GUITAR("guitar", R.drawable.guitar, R.string.preset_image_guitar, PresetImageCategory.DAILY),
    LISTEN("listen", R.drawable.listen, R.string.preset_image_listen, PresetImageCategory.DAILY),
    OUT("out", R.drawable.out, R.string.preset_image_out, PresetImageCategory.SPORT),
    SING("sing", R.drawable.sing, R.string.preset_image_sing, PresetImageCategory.DAILY),
    SWIM("swim", R.drawable.swim, R.string.preset_image_swim, PresetImageCategory.SPORT);

    companion object {
        // 构建静态 Map，通过字符串 resName 做到 O(1) 查找
        private val nameMap: Map<String, PresetImage> by lazy {
            entries.associateBy { it.resName }
        }

        /**
         * 数据库恢复场景：根据存储的字符串名称查找枚举
         * 如果未找到，默认返回第一个图片（如 BRUSH）
         */
        fun fromResName(name: String?): PresetImage {
            return nameMap[name] ?: BRUSH
        }

        /**
         * 按分类排好的图片：日常在前，运动在后，分类内部保持原有相对顺序。
         */
        val allImages: List<PresetImage> by lazy {
            entries.sortedWith(compareBy({ it.category.ordinal }, { it.ordinal }))
        }

        private val categoryStartPages: Map<PresetImageCategory, Int> by lazy {
            PresetImageCategory.entries.associateWith { category ->
                allImages.indexOfFirst { it.category == category }.coerceAtLeast(0)
            }
        }

        fun startPageOf(category: PresetImageCategory): Int = categoryStartPages.getValue(category)

        /**
         * 随机获取 5 张不重复图片
         */
        val fiveRandomImages: List<PresetImage>
            get() = entries.shuffled().take(5)

        val defaultImage = BRUSH
    }
}
