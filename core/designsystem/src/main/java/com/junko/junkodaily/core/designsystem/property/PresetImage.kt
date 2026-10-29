package com.junko.junkodaily.core.designsystem.property

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.junko.junkodaily.core.designsystem.R

enum class PresetImage(
    val resName: String,
    @DrawableRes val resId: Int,
    @StringRes val nameResId: Int
) {
    BRUSH("brush", R.drawable.brush, R.string.preset_image_brush),
    BICYCLE("bicycle", R.drawable.bicycle, R.string.preset_image_bicycle),
    RUN("run", R.drawable.run, R.string.preset_image_run),
    WORK("work", R.drawable.work, R.string.preset_image_work),
    BEDMAKING("bedmaking", R.drawable.bedmaking, R.string.preset_image_bedmaking),
    CAT("cat", R.drawable.cat, R.string.preset_image_cat),
    CHARGE("charge", R.drawable.charge, R.string.preset_image_charge),
    CLEAN("clean", R.drawable.clean, R.string.preset_image_clean),
    COOK("cook", R.drawable.cook, R.string.preset_image_cook),
    DANCE("dance", R.drawable.dance, R.string.preset_image_dance),
    DRINK("drink", R.drawable.drink, R.string.preset_image_drink),
    EARLY("early", R.drawable.early, R.string.preset_image_early),
    FITNESS("fitness", R.drawable.fitness, R.string.preset_image_fitness),
    FRUIT("fruit", R.drawable.fruit, R.string.preset_image_fruit),
    MAKEUP("makeup", R.drawable.makeup, R.string.preset_image_makeup),
    MEDITATION("mediataion", R.drawable.mediataion, R.string.preset_image_mediataion),
    NEATEN("neaten", R.drawable.neaten, R.string.preset_image_neaten),
    PHOTOGRAPH("photograph", R.drawable.photograph, R.string.preset_image_photograph),
    SKATE("skate", R.drawable.skate, R.string.preset_image_skate),
    SKIPPING("skipping", R.drawable.skipping, R.string.preset_image_skipping),
    SHIT("shit", R.drawable.shit, R.string.preset_image_shit),
    SLEEP("sleep", R.drawable.sleep, R.string.preset_image_sleep),
    STUDY("study", R.drawable.study, R.string.preset_image_study),
    VEGETABLES("vegetables", R.drawable.vegetables, R.string.preset_image_vegetables),
    WALK("walk", R.drawable.walk, R.string.preset_image_walk),
    WASH("wash", R.drawable.wash, R.string.preset_image_wash),
    YOGA("yoga", R.drawable.yoga, R.string.preset_image_yoga),
    BADMINTON("badminton", R.drawable.badminton, R.string.preset_image_badminton),
    COMPUTER("computer", R.drawable.computer, R.string.preset_image_computer),
    GUITAR("guitar", R.drawable.guitar, R.string.preset_image_guitar),
    LISTEN("listen", R.drawable.listen, R.string.preset_image_listen),
    OUT("out", R.drawable.out, R.string.preset_image_out),
    SING("sing", R.drawable.sing, R.string.preset_image_sing),
    SWIM("swim", R.drawable.swim, R.string.preset_image_swim);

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
         * 替代原来的 PresetImageList（获取所有枚举列表）
         */
        val allImages: List<PresetImage> get() = entries

        /**
         * 随机获取 5 张不重复图片
         */
        val fiveRandomImages: List<PresetImage>
            get() = entries.shuffled().take(5)

        val defaultImage = BRUSH
    }
}
