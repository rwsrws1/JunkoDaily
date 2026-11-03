package com.junko.junkodaily.core.designsystem.property

import android.content.Context
import android.content.res.AssetManager
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import com.junko.junkodaily.core.designsystem.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * assets/icons 下的图标。卡片图片字段用 [PREFIX] 开头，和预设图的 resName 区分。
 * 人物不单独成类，子目录（手势、身体等）直接作为分类。
 * 同一姿势的浅色到深色肤色素材已删除，只保留 default；读取时仍会跳过肤色后缀。
 */
object AssetIcons {
    const val PREFIX = "asset:"
    private const val ROOT = "icons"

    private val skinToneSuffix = Regex("""_3d_(?:light|medium-light|medium|medium-dark|dark)\.webp$""")
    private val cacheMutex = Mutex()

    @Volatile
    private var cachedSections: List<AssetIconSection>? = null

    fun isAsset(value: String?): Boolean = value?.startsWith(PREFIX) == true

    /** 相对 assets 根目录的路径，例如 icons/smileys/alien_3d.webp */
    fun assetPath(value: String?): String? {
        if (!isAsset(value)) return null
        return value?.removePrefix(PREFIX)?.takeIf { it.isNotEmpty() }
    }

    fun storageKey(assetPath: String): String = PREFIX + assetPath

    suspend fun sections(context: Context): List<AssetIconSection> {
        cachedSections?.let { return it }
        val assets = context.applicationContext.assets
        return withContext(Dispatchers.IO) {
            cacheMutex.withLock {
                cachedSections ?: load(assets).also { cachedSections = it }
            }
        }
    }

    private fun load(assets: AssetManager): List<AssetIconSection> {
        val folders = assets.list(ROOT).orEmpty()
        val folderSet = folders.toSet()
        val knownFolders = Category.entries.map { it.folder }.toSet()
        val known = Category.entries.flatMap { category ->
            if (category.folder !in folderSet) {
                emptyList()
            } else if (category == Category.PEOPLE) {
                peopleSections(assets)
            } else {
                listOfNotNull(
                    buildSection(
                        assets = assets,
                        folder = category.folder,
                        titleResId = category.titleResId,
                        titleFallback = ""
                    )
                )
            }
        }
        val extras = folders
            .filter { it !in knownFolders && !it.endsWith(".webp") }
            .sorted()
            .mapNotNull { folder ->
                buildSection(
                    assets = assets,
                    folder = folder,
                    titleResId = null,
                    titleFallback = folder
                )
            }
        return known + extras
    }

    /** 人物子目录提升为顶层分类，不再包一层「人物」。 */
    private fun peopleSections(assets: AssetManager): List<AssetIconSection> {
        val parent = Category.PEOPLE.folder
        val path = "$ROOT/$parent"
        return orderSubdirs(parent, childDirectories(assets, path)).mapNotNull { sub ->
            val icons = webpIn(assets, "$path/$sub")
            if (icons.isEmpty()) return@mapNotNull null
            val (titleResId, titleFallback) = groupTitle(parent, sub)
            AssetIconSection(
                id = "$parent/$sub",
                titleResId = titleResId,
                titleFallback = titleFallback,
                groups = listOf(
                    AssetIconGroup(
                        titleResId = null,
                        titleFallback = "",
                        icons = icons
                    )
                )
            )
        }
    }

    private fun buildSection(
        assets: AssetManager,
        folder: String,
        @StringRes titleResId: Int?,
        titleFallback: String,
    ): AssetIconSection? {
        val path = "$ROOT/$folder"
        val subdirs = childDirectories(assets, path)
        val groups = if (subdirs.isEmpty()) {
            val icons = webpIn(assets, path)
            if (icons.isEmpty()) return null
            listOf(AssetIconGroup(titleResId = null, titleFallback = "", icons = icons))
        } else {
            buildList {
                val direct = webpIn(assets, path)
                if (direct.isNotEmpty()) {
                    add(AssetIconGroup(titleResId = null, titleFallback = "", icons = direct))
                }
                for (sub in orderSubdirs(folder, subdirs)) {
                    val icons = webpIn(assets, "$path/$sub")
                    if (icons.isEmpty()) continue
                    val (resId, fallback) = groupTitle(folder, sub)
                    add(AssetIconGroup(titleResId = resId, titleFallback = fallback, icons = icons))
                }
            }
        }
        if (groups.isEmpty()) return null
        return AssetIconSection(
            id = folder,
            titleResId = titleResId,
            titleFallback = titleFallback,
            groups = groups
        )
    }

    private fun childDirectories(assets: AssetManager, path: String): List<String> {
        return assets.list(path).orEmpty().filter { name ->
            !name.endsWith(".webp") && assets.list("$path/$name").orEmpty().isNotEmpty()
        }
    }

    private fun webpIn(assets: AssetManager, path: String): List<String> {
        return assets.list(path).orEmpty()
            .asSequence()
            .filter { it.endsWith(".webp") && !skinToneSuffix.containsMatchIn(it) }
            .sorted()
            .map { "$path/$it" }
            .toList()
    }

    private fun orderSubdirs(parent: String, subdirs: List<String>): List<String> {
        if (parent != Category.PEOPLE.folder) return subdirs.sorted()
        val rank = peopleGroupOrder.withIndex().associate { it.value to it.index }
        return subdirs.sortedWith(compareBy({ rank[it] ?: Int.MAX_VALUE }, { it }))
    }

    private fun groupTitle(parent: String, sub: String): Pair<Int?, String> {
        if (parent == Category.PEOPLE.folder) {
            val resId = peopleGroupTitles[sub]
            if (resId != null) return resId to ""
        }
        return null to sub
    }

    private enum class Category(
        val folder: String,
        @StringRes val titleResId: Int,
    ) {
        SMILEYS("smileys", R.string.asset_icon_category_smileys),
        PEOPLE("people", R.string.asset_icon_category_people),
        ANIMALS("animals", R.string.asset_icon_category_animals),
        FOOD("food", R.string.asset_icon_category_food),
        ACTIVITIES("activities", R.string.asset_icon_category_activities),
        TRAVEL("travel", R.string.asset_icon_category_travel),
        OBJECTS("objects", R.string.asset_icon_category_objects),
        SYMBOLS("symbols", R.string.asset_icon_category_symbols),
        FLAGS("flags", R.string.asset_icon_category_flags),
    }

    private val peopleGroupOrder = listOf(
        "gestures",
        "body",
        "appearance",
        "actions",
        "sports",
        "jobs",
        "fantasy",
    )

    private val peopleGroupTitles = mapOf(
        "gestures" to R.string.asset_icon_group_gestures,
        "body" to R.string.asset_icon_group_body,
        "appearance" to R.string.asset_icon_group_appearance,
        "actions" to R.string.asset_icon_group_actions,
        "sports" to R.string.asset_icon_group_sports,
        "jobs" to R.string.asset_icon_group_jobs,
        "fantasy" to R.string.asset_icon_group_fantasy,
    )
}

data class AssetIconGroup(
    @StringRes val titleResId: Int?,
    val titleFallback: String,
    val icons: List<String>,
)

data class AssetIconSection(
    val id: String,
    @StringRes val titleResId: Int?,
    val titleFallback: String,
    val groups: List<AssetIconGroup>,
)

@Composable
fun AssetIconImage(
    assetPath: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val context = LocalContext.current
    val request = remember(context, assetPath) {
        ImageRequest.Builder(context)
            .data("file:///android_asset/$assetPath")
            .build()
    }
    Image(
        painter = rememberAsyncImagePainter(request),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
}
