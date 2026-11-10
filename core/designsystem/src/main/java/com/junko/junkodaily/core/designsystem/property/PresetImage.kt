package com.junko.junkodaily.core.designsystem.property

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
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
    BRUSH("brush", R.drawable.main_icon, R.string.preset_image_brush, PresetImageCategory.DAILY),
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
    THINK("think", R.drawable.think, R.string.preset_image_think, PresetImageCategory.DAILY),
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

        // 应用级全局位图缓存，避免页面切换 Composition 销毁后重复在主线程解码 1024x1024 WebP 大图
        private val bitmapPainterCache = object : LruCache<Int, BitmapPainter>(40) {}

        /**
         * 数据库恢复场景：根据存储的字符串名称查找枚举
         * 如果未找到，默认返回第一个图片（如 BRUSH）
         */
        fun fromResName(name: String?): PresetImage {
            return nameMap[name] ?: BRUSH
        }

        /**
         * 获取或解码降采样后的缓存 BitmapPainter（1024x1024 -> 512x512，内存降低 75% 且跨页面复用）
         */
        fun getOrDecodePainter(context: Context, @DrawableRes resId: Int): BitmapPainter? {
            bitmapPainterCache.get(resId)?.let { return it }
            val options = BitmapFactory.Options().apply {
                inSampleSize = 2
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val bitmap = BitmapFactory.decodeResource(context.resources, resId, options) ?: return null
            val imageBitmap: ImageBitmap = bitmap.asImageBitmap()
            imageBitmap.prepareToDraw()
            val painter = BitmapPainter(imageBitmap)
            bitmapPainterCache.put(resId, painter)
            return painter
        }

        /**
         * 后台预热习惯图片资源并上传准备绘制，避免进入 ChartScreen 时主线程同步解码
         */
        fun preloadImages(context: Context, resNames: Iterable<String>) {
            for (name in resNames) {
                if (AssetIcons.isAsset(name)) continue
                val resId = fromResName(name).resId
                if (bitmapPainterCache.get(resId) == null) {
                    getOrDecodePainter(context, resId)
                }
            }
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

@Composable
fun rememberPresetImagePainter(@DrawableRes resId: Int): Painter {
    if (LocalInspectionMode.current) {
        return painterResource(resId)
    }
    val context = LocalContext.current
    return remember(context, resId) {
        PresetImage.getOrDecodePainter(context.applicationContext, resId)
    } ?: painterResource(resId)
}

/**
 * 图标选择器格子里的预设图。按格子尺寸在后台解码，
 * 避免第一次打开时在主线程解码整屏 1024 以上的 WebP。
 */
@Composable
fun PresetIconImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    if (LocalInspectionMode.current) {
        Image(
            painter = painterResource(resId),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
        )
        return
    }
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
    )
}
