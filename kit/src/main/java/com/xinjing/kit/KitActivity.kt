package com.xinjing.kit

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import android.content.pm.ActivityInfo
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke as DrawStroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

class KitActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        runCatching {
            window.colorMode = ActivityInfo.COLOR_MODE_WIDE_COLOR_GAMUT
        }
        setContent {
            KitTheme {
                KitApp()
            }
        }
    }
}

private fun stateArt(id: String): Int = when (id) {
    "oppressed" -> R.drawable.st_oppressed
    "sad" -> R.drawable.st_sad
    "anxious" -> R.drawable.st_anxious
    "angry" -> R.drawable.st_angry
    "numb" -> R.drawable.st_numb
    "panic" -> R.drawable.st_panic
    "sleep" -> R.drawable.st_sleep
    else -> R.drawable.st_irritated
}

private data class TQ(val q: String, val opts: List<Pair<String, String>>)

private val triage = listOf(
    TQ(
        "现在身体是什么感觉？",
        listOf(
            "绷着：肩膀僵、心跳快、手抖、喘不上气" to "anxious",
            "沉的：胸口堵、想哭、说不出话" to "oppressed",
            "空的：像隔了一层玻璃，摸不到自己" to "numb"
        )
    ),
    TQ(
        "现在最想做什么？",
        listOf(
            "想哭，或者已经在哭了" to "sad",
            "想砸东西、想吼出来" to "angry",
            "想躺下、什么都不想管" to "panic",
            "脑子停不下来，一件事来回转" to "anxious",
            "什么都不想做，也睡不着" to "sleep",
            "一点小事就烦，谁说话都想顶回去" to "irritated"
        )
    )
)

private val changelog = listOf(
    "2.1 现在页：首页砍掉「声音」说明，「我的工具箱」有记录才出现；「撑不住了」列表末尾直接给热线。",
    "2.1 加了「上次用过」：用过的动作在首页顶部一点就进，不用再选一遍状态。",
    "2.1 「说不上来」从三个问题减到两个，全是选择题，选完直接进对应动作。",
    "2.1 图标的热气改成三条线（吸—屏—呼），桌面上更容易认出来。",
    "2.0 改名「缓一缓」，换暖茶杯图标。",
    "2.0 加了「说一句『我现在不太好』」。",
    "1.9 麻木的提示每个页面都有；首页压缩一块。",
    "1.8 20 分钟改 3 分钟；加震动模式；做完没用也不算你的错。"
)

private val heroLines = listOf(
    "现在是难的时候，没关系。",
    "你已经撑了很久了。",
    "难受不需要理由，也不用被谁批准。",
    "先照顾好这一分钟，剩下的之后再说。",
    "能打开这个 App，就已经在往前走了。",
    "不用马上好起来，慢慢来也算数。",
    "你不需要表现得很坚强。"
)

@Composable
fun KitApp() {
    val ctx = LocalContext.current
    val voice = remember { VoicePlayer(ctx) }
    val tts = remember { Speaker(ctx) }
    val stats = remember { KitStats(ctx) }
    var voiceOn by remember { mutableStateOf(true) }
    var haptics by remember { mutableStateOf(false) }
    var micReady by remember { mutableStateOf(false) }

    var tab by remember { mutableIntStateOf(0) }
    var triageOn by remember { mutableStateOf(false) }
    var moreOn by remember { mutableStateOf(false) }
    var friendOn by remember { mutableStateOf(false) }
    var stateId by remember { mutableStateOf<String?>(null) }
    var toolId by remember { mutableStateOf<String?>(null) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(voiceOn) {
        voice.enabled = voiceOn
        tts.enabled = voiceOn
        if (!voiceOn) {
            voice.stop()
            tts.stop()
        }
    }
    LaunchedEffect(Unit) {
        tts.init { ok -> micReady = ok }
    }
    DisposableEffect(Unit) {
        onDispose {
            voice.release()
            tts.shutdown()
        }
    }

    val tl = toolId
    val st = stateId
    val inSub = friendOn || moreOn || triageOn || (running && tl != null) || tl != null || st != null

    val dial = {
        try {
            ctx.startActivity(
                Intent(Intent.ACTION_DIAL, Uri.parse("tel:12356"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (e: Exception) {
            // ignore
        }
    }

    Box(Modifier.fillMaxSize().background(BgTop)) {
      Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) {
        when {
            friendOn -> {
                BackHandler { friendOn = false }
                FriendScreen(
                    onBack = { friendOn = false },
                    onCall = { dial() },
                    onSelfPanic = {
                        friendOn = false
                        stateId = "panic"
                    }
                )
            }
            moreOn -> {
                BackHandler { moreOn = false }
                MoreStatesScreen(
                    onBack = { moreOn = false },
                    onPick = {
                        moreOn = false
                        stateId = it
                    }
                )
            }
            triageOn -> {
                BackHandler { triageOn = false }
                TriageScreen(
                    onBack = { triageOn = false },
                    onPick = { id ->
                        triageOn = false
                        stateId = id
                    }
                )
            }
            running && tl != null -> {
                BackHandler { running = false; voice.stop() }
                RunScreen(
                    tool = Kit.tool(tl),
                    voice = voice,
                    tts = tts,
                    ttsReady = micReady,
                    voiceOn = voiceOn,
                    onVoice = { voiceOn = !voiceOn },
                    stats = stats,
                    haptics = haptics,
                    onHaptics = { haptics = !haptics },
                    onDone = { running = false }
                )
            }
            tl != null -> {
                BackHandler { toolId = null }
                DetailScreen(
                    tool = Kit.tool(tl),
                    art = stateArt(st ?: "numb"),
                    stateId = st ?: "numb",
                    voiceOn = voiceOn,
                    onVoice = { voiceOn = !voiceOn },
                    onBack = { toolId = null },
                    onStart = {
                        stats.pushRecent(tl)
                        voice.play("start")
                        running = true
                    }
                )
            }
            st != null -> {
                BackHandler { stateId = null }
                ToolsScreen(
                    state = Kit.state(st),
                    onBack = { stateId = null },
                    onPick = { toolId = it }
                )
            }
            else -> {
                val pageBackdrop = rememberLayerBackdrop()
                var scrolling by remember { mutableStateOf(false) }
                var lastScrollAt by remember { mutableLongStateOf(0L) }
                val scrollConn = remember {
                    object : NestedScrollConnection {
                        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                            lastScrollAt = System.currentTimeMillis()
                            if (!scrolling) scrolling = true
                            return Offset.Zero
                        }
                    }
                }
                LaunchedEffect(Unit) {
                    while (true) {
                        delay(60)
                        if (scrolling && System.currentTimeMillis() - lastScrollAt > 120) scrolling = false
                    }
                }
                Box(
                    Modifier
                        .fillMaxSize()
                        .nestedScroll(scrollConn)
                        .layerBackdrop(pageBackdrop)
                ) {
                when (tab) {
                    0 -> HomeTab(
                        onGoFunc = { tab = 1 },
                        stats = stats
                    )
                    1 -> FuncTab(
                        onPickState = { stateId = it },
                        onTriage = { triageOn = true },
                        onMore = { moreOn = true },
                        onFriend = { friendOn = true },
                        onOpenTool = { id ->
                            toolId = id
                            running = true
                            voice.play("start")
                        },
                        recent = remember { stats.recentList() }
                    )
                    2 -> RecTab(
                        stats = stats,
                        onOpenTool = { id ->
                            toolId = id
                            running = true
                            voice.play("start")
                        },
                        onEnable = { stats.enabled = true },
                        onClear = { stats.clear() }
                    )
                    else -> MineTab(
                        voiceOn = voiceOn,
                        onVoice = { voiceOn = !voiceOn },
                        haptics = haptics,
                        onHaptics = { haptics = !haptics },
                        stats = stats,
                        onDial = { dial() }
                    )
                }
                }
                Box(Modifier.align(Alignment.BottomCenter)) {
                    BottomNav(tab, { tab = it }, pageBackdrop, haptics, scrolling)
                }
            }
        }
      }
    }
}

/* ---------------- 通用背景 ---------------- */

/** 背景：竖向暖色渐变 + 三团柔光，避免整屏一个色块。 */
@Composable
private fun AmbientBg(tint: Color = Peach, tint2: Color = Lilac) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgTop, BgMid, BgBottom)))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(tint.copy(alpha = 0.44f), Color.Transparent),
                    center = Offset(w * 0.86f, h * 0.06f),
                    radius = w * 0.78f
                ),
                radius = w * 0.78f,
                center = Offset(w * 0.86f, h * 0.06f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(tint2.copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(w * 0.06f, h * 0.42f),
                    radius = w * 0.66f
                ),
                radius = w * 0.66f,
                center = Offset(w * 0.06f, h * 0.42f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFDDD1FF).copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(w * 0.75f, h * 0.92f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.75f, h * 0.92f)
            )
        }
    }
}

@Composable
fun WarmPage(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        AmbientBg()
        content()
    }
}

/* ---------------- 首页 ---------------- */

@Composable
private fun HomeTab(onGoFunc: () -> Unit, stats: KitStats) {
    WarmPage {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 118.dp)
        ) {
            var qi by remember { mutableIntStateOf(0) }
            LaunchedEffect(Unit) {
                while (true) {
                    delay(6000)
                    qi = (qi + 1) % heroLines.size
                }
            }
            val hour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
            val greet = when {
                hour < 5 -> "还没睡啊"
                hour < 11 -> "早上好"
                hour < 14 -> "中午了"
                hour < 18 -> "下午好"
                hour < 23 -> "晚上好"
                else -> "夜深了"
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(greet, color = Ink, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "缓一缓 · 离线情绪急救",
                        color = Ink3,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }
                Box(Modifier.size(44.dp).clip(CircleShape).glass(100, 0.5f)) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = R.mipmap.ic_launcher),
                            contentDescription = null,
                            modifier = Modifier.size(30.dp).clip(RoundedCornerShape(9.dp))
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))) {
                Image(
                    painter = painterResource(id = R.drawable.hero),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1.7f)
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.7f)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x00FFFFFF), Color(0x1AF0EAFF), Color(0xF2FFF6EC))
                            )
                        )
                )
                Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                    Crossfade(targetState = qi, animationSpec = tween(700), label = "hero") { i ->
                        Text(
                            heroLines[i],
                            color = WarmDeep,
                            fontSize = 19.sp,
                            lineHeight = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "不用做对，做一半就算数。",
                        color = Color(0xFF7E5A4C),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Sheet(padding = 18) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("今天", color = Ink3, fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        val recentId = runCatching { stats.recentList().firstOrNull() }.getOrNull()
                        val recentName = recentId?.let { runCatching { Kit.tool(it).name }.getOrNull() }
                        Text(
                            if (recentName != null) "最近做过：$recentName" else "还没开始，什么时候都行",
                            color = Ink,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (stats.hasData() || stats.enabled) {
                        Text("看记录", color = Peach, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            FilledPill("看看现在怎么办 →", Modifier.fillMaxWidth(), onGoFunc)

            Spacer(Modifier.height(18.dp))
            CrisisNote()
        }
    }
}

/* ---------------- 功能页 ---------------- */

@Composable
private fun FuncTab(
    onPickState: (String) -> Unit,
    onTriage: () -> Unit,
    onMore: () -> Unit,
    onFriend: () -> Unit,
    onOpenTool: (String) -> Unit,
    recent: List<String>
) {
    WarmPage {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 118.dp)
        ) {
            PageHeader("功能", "挑一个最接近的，工具替你排顺序")

            Spacer(Modifier.height(16.dp))
            var seg by remember { mutableIntStateOf(0) }
            Segmented(listOf("我现在这样", "全部方法"), seg) { seg = it }

            Spacer(Modifier.height(18.dp))

            if (seg == 0) {
                if (recent.isNotEmpty()) {
                    Text("上次用过", color = Ink3, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    Row {
                        recent.take(3).forEach { id ->
                            val nm = runCatching { Kit.tool(id).name }.getOrNull() ?: id
                            Box(
                                Modifier
                                    .padding(end = 8.dp)
                                    .glass(100, 0.5f)
                                    .clickable { onOpenTool(id) }
                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                            ) {
                                Text(nm, color = Color(0xFF5B3FD6), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                }

                Text("你现在更接近哪一种？", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                val primary = Kit.primary.map { Kit.state(it) }
                primary.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { s -> StateTile(s, Modifier.weight(1f)) { onPickState(s.id) } }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                }

                Row(
                    Modifier
                        .fillMaxWidth()
                        .glass(18, 0.46f)
                        .clickable { onMore() }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "更多状态：伤心 · 愤怒 · 麻木 · 烦躁",
                        color = Ink2, fontSize = 12.5.sp, modifier = Modifier.weight(1f)
                    )
                    Text("→", color = Peach, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.verticalGradient(listOf(Color(0x33B9A6FF), Color(0x1AA78BFA))))
                        .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(20.dp))
                        .clickable { onTriage() }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("说不上来 / 都有点", color = Color(0xFF4B3C7A), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(3.dp))
                        Text("两道选择题，帮你找到现在最该做的那一个", color = Color(0xFF7C6C9E), fontSize = 11.sp)
                    }
                    Text("开始 →", color = Color(0xFF5B3FD6), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xCCE9F4EF))
                        .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(20.dp))
                        .clickable { onFriend() }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("不是我，是我朋友", color = Color(0xFF2F6B57), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(3.dp))
                        Text("他说他撑不住了，我该说什么、不该说什么", color = Color(0xFF5D8B7A), fontSize = 11.sp)
                    }
                    Text("→", color = Color(0xFF2F6B57), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                val tags = remember { listOf("全部") + Kit.tools.map { it.tag }.distinct() }
                var tag by remember { mutableIntStateOf(0) }
                SegmentedSmall(tags, tag) { tag = it }

                Spacer(Modifier.height(16.dp))
                val list = if (tag == 0) Kit.tools else Kit.tools.filter { it.tag == tags[tag] }
                Text("${list.size} 个方法", color = Ink3, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                list.forEach { t ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .glass(20, 0.56f)
                            .clickable { onOpenTool(t.id) }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(t.name, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(Color(0x1A7C5CFF))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(t.tag, color = Peach, fontSize = 10.sp)
                                }
                            }
                            Text(
                                t.summary, color = Ink2, fontSize = 12.sp,
                                lineHeight = 18.sp, modifier = Modifier.padding(top = 5.dp)
                            )
                        }
                        Text("${t.minutes} 分钟", color = Ink3, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

/** 横向可滑的小胶囊分类 */
@Composable
private fun SegmentedSmall(labels: List<String>, current: Int, onPick: (Int) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        labels.forEachIndexed { i, l ->
            val on = i == current
            Box(
                Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(if (on) Brush.verticalGradient(listOf(Color(0xFF9B7DFF), Color(0xFF7C5CFF))) else Brush.verticalGradient(listOf(Color(0x8CFFFFFF), Color(0x66FFFFFF))))
                    .border(1.dp, if (on) Color(0x33FFFFFF) else Color(0x99FFFFFF), RoundedCornerShape(100.dp))
                    .clickable { onPick(i) }
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Text(l, color = if (on) Color.White else Ink2, fontSize = 13.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

@Composable
fun StateTile(s: State, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFFFFFFF))
            .border(1.dp, s.color.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
            .clickable { onClick() }
    ) {
        Column {
            Box {
                Image(
                    painter = painterResource(id = stateArt(s.id)),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x00FFFFFF), Color(0x66FFF9F2))
                            )
                        )
                )
            }
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(s.color.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            s.label.take(1),
                            color = s.color,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(s.label, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(4.dp))
                Text(s.sub, color = Ink3, fontSize = 11.sp, lineHeight = 15.sp)
            }
        }
    }
}

/* ---------------- 三问定位 ---------------- */

@Composable
private fun TriageScreen(onBack: () -> Unit, onPick: (String) -> Unit) {
    var answers by remember { mutableStateOf<List<String>>(emptyList()) }
    val step = answers.size

    WarmPage {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("说不上来也没关系", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("随便选，越像越好", color = Ink2, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                }
                SmallPill("返回") { onBack() }
            }

            Spacer(Modifier.height(20.dp))

            Row {
                repeat(2) { i ->
                    Box(
                        Modifier
                            .padding(end = 5.dp)
                            .size(width = 30.dp, height = 4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (i <= step) Peach else Color(0x22C9BFF0))
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            if (step < 2) {
                val q = triage[step]
                Text("第 " + (step + 1) + " 问", color = Peach, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(q.q, color = Ink, fontSize = 19.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))

                q.opts.forEach { opt ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Card)
                            .border(1.dp, CardEdge, RoundedCornerShape(18.dp))
                            .clickable { answers = answers + opt.second }
                            .padding(16.dp)
                    ) {
                        Text(opt.first, color = Ink, fontSize = 14.sp, lineHeight = 21.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                }

                if (step > 0) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "上一题选错了？",
                        color = Ink3,
                        fontSize = 12.sp,
                        modifier = Modifier.clickable { answers = answers.dropLast(1) }
                    )
                }
            } else {
                // 第一问算 1 分，第二问更具体，算 2 分
                val score = answers.mapIndexed { i, id -> id to (if (i == 0) 1 else 2) }
                    .groupingBy { it.first }.fold(0) { acc, e -> acc + e.second }
                val winner = score.maxByOrNull { it.value }?.key ?: "anxious"
                LaunchedEffect(winner) { onPick(winner) }
            }

            Spacer(Modifier.height(20.dp))
            CrisisNote()
            Spacer(Modifier.height(24.dp))
        }
    }
}

/* ---------------- 危机出口 ---------------- */

@Composable
fun CrisisNote() {
    val ctx = LocalContext.current
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFF5F2FB))
            .border(1.dp, Color(0xFFEDE8FA), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column {
            Text(
                "如果这些都不管用，或者你现在比刚才更难受了——",
                color = Color(0xFF6B4B3E),
                fontSize = 13.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "这不是你的错，也不是练习没做好。有些东西需要人帮忙，不是靠自己撑。",
                color = Color(0xFF6E6E6E),
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF4F1FF))
                    .clickable {
                        try {
                            ctx.startActivity(
                                Intent(Intent.ACTION_DIAL, Uri.parse("tel:12356"))
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        } catch (e: Exception) {
                            // ignore
                        }
                    }
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("全国心理援助热线 12356", color = Color(0xFF2F6B57), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("24 小时 · 免费", color = Color(0xFF6E9B8A), fontSize = 11.sp)
                }
                Text("拨打", color = Color(0xFF2F6B57), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "也可以打给任何一个你信得过的人，只说一句：我现在不太好。",
                color = Color(0xFF6E6E6E),
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}

/* ---------------- 工具列表 ---------------- */

@Composable
private fun ToolsScreen(state: State, onBack: () -> Unit, onPick: (String) -> Unit) {
    WarmPage {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        state.label,
                        color = Ink,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "按顺序来，第一个最急，后两个是备选",
                        color = Ink2,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                SmallPill("返回") { onBack() }
            }

            Spacer(Modifier.height(16.dp))

            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))) {
                Image(
                    painter = painterResource(id = stateArt(state.id)),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x11FFFFFF), Color(0xAAFFF9F2))
                            )
                        )
                )
            }

            Spacer(Modifier.height(16.dp))

            if (state.id == "numb") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFF3EFFA))
                        .border(1.dp, Color(0xFFE4DAFB), RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        "麻木不是矫情，是大脑在保护你。但如果这种「空」已经超过两周，"
                            + "或者你开始觉得活着没意思——那不是练习能解决的，需要找人。",
                        color = Color(0xFF4B3C7A),
                        fontSize = 12.sp,
                        lineHeight = 19.sp
                    )
                }
                Spacer(Modifier.height(12.dp))
            }

            Kit.toolsOf(state.id).forEachIndexed { i, t ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(state.color.copy(alpha = 0.07f), Color(0xFFFFFFFF))
                            )
                        )
                        .border(1.dp, state.color.copy(alpha = 0.20f), RoundedCornerShape(24.dp))
                        .clickable { onPick(t.id) }
                        .padding(18.dp)
                ) {
                    Row {
                        Box(
                            Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(state.color.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "" + (i + 1),
                                color = state.color,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(t.name, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(5.dp))
                            Text(t.summary, color = Ink2, fontSize = 13.sp, lineHeight = 19.sp)
                            Spacer(Modifier.height(9.dp))
                            Row {
                                TinyTag(t.tag)
                                Spacer(Modifier.width(6.dp))
                                TinyTag(t.minutes.toString() + " 分钟")
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            if (state.id == "panic") {
                Text(
                    "三个都试了还是不行？那就别自己撑了。",
                    color = Ink2,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                CrisisNote()
            }

            Spacer(Modifier.height(26.dp))
        }
    }
}

/* ---------------- 详情 ---------------- */

@Composable
private fun DetailScreen(
    tool: Tool,
    art: Int,
    stateId: String,
    voiceOn: Boolean,
    onVoice: () -> Unit,
    onBack: () -> Unit,
    onStart: () -> Unit
) {
    WarmPage {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    tool.name,
                    color = Ink,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                VoicePill(voiceOn, onVoice)
                Spacer(Modifier.width(8.dp))
                SmallPill("返回") { onBack() }
            }

            Spacer(Modifier.height(12.dp))

            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = art),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x22FFFFFF), Color(0xCCFFF9F2), Color(0xF2FFF9F2))
                            )
                        )
                )
                Row(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xCCFFFFFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            tool.tag.take(1),
                            color = Color(0xFF4B3C7A),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("建议现在做这一件", color = Color(0xFF8A5F4C), fontSize = 11.sp)
                        Text(
                            tool.minutes.toString() + " 分钟 · " + tool.tag,
                            color = WarmDeep,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (stateId == "numb") {
                Spacer(Modifier.height(14.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFF3EFFA))
                        .border(1.dp, Color(0xFFE4DAFB), RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            "麻木不是矫情，是大脑在保护你。",
                            color = Color(0xFF4B3C7A),
                            fontSize = 12.5.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "但如果这种「空」已经持续超过两周，或者你开始觉得活着没意思——这不是练习能解决的，需要找人。",
                            color = Color(0xFF6F5C86),
                            fontSize = 12.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(tool.summary, color = Ink, fontSize = 15.sp, lineHeight = 24.sp)

            Spacer(Modifier.height(18.dp))

            SoftSection("为什么有用", Peach) {
                Text(tool.science, color = Ink2, fontSize = 13.sp, lineHeight = 21.sp)
                Spacer(Modifier.height(10.dp))
                val plain = Kit.plain[tool.id]
                if (!plain.isNullOrBlank()) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFFFFDF6))
                            .padding(12.dp)
                    ) {
                        Text(
                            "简单说：" + plain,
                            color = Color(0xFF8A5F45),
                            fontSize = 12.5.sp,
                            lineHeight = 19.sp
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }
                val ev = Kit.evidence[tool.id] ?: 2
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "\u25CF".repeat(ev) + "\u25CB".repeat(3 - ev),
                        color = Peach,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        when (ev) {
                            3 -> "有对照实验支持"
                            2 -> "有研究支持，样本较小"
                            else -> "临床经验，普遍使用"
                        },
                        color = Ink3,
                        fontSize = 11.sp
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("依据：" + tool.source, color = Ink3, fontSize = 11.sp, lineHeight = 17.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    "研究对象多是健康成年人，和你此刻的处境不完全一样，效果会有差别。",
                    color = Ink3,
                    fontSize = 10.5.sp,
                    lineHeight = 16.sp
                )
            }

            Spacer(Modifier.height(14.dp))

            SoftSection("怎么做", Mint) {
                if (tool.kind == Kind.BREATH) {
                    val pat = tool.phases.joinToString(" · ") { it.label + " " + it.seconds + " 秒" }
                    Text(pat + "，共 " + tool.rounds + " 轮。", color = Ink2, fontSize = 13.sp, lineHeight = 21.sp)
                } else if (tool.kind == Kind.WRITE) {
                    Text(tool.prompt, color = Ink2, fontSize = 13.sp, lineHeight = 21.sp)
                } else {
                    tool.steps.forEachIndexed { i, s ->
                        Text(
                            "" + (i + 1) + ". " + s,
                            color = Ink2,
                            fontSize = 13.sp,
                            lineHeight = 21.sp,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                }
            }

            val warn = when (tool.id) {
                "write" -> "如果写着写着越来越难受，停下来，不用写完。写一半就关掉也是可以的。"
                "cry" -> "如果哭完反而更空、更冷，不要再往下挖，起来动一动，找个亮的地方。"
                "scan" -> "如果扫到某个部位突然想起很糟的事，立刻睁眼、坐起来，别硬做完。"
                else -> ""
            }
            if (warn.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFFFFDF6))
                        .border(1.dp, Color(0xFFE6DEFB), RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    Text(warn, color = Color(0xFF94603F), fontSize = 12.sp, lineHeight = 19.sp)
                }
            }

            if (tool.coach.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                SoftSection("小提示", Gold) {
                    Text(tool.coach, color = Color(0xFF9A6B2E), fontSize = 13.sp, lineHeight = 20.sp)
                }
            }

            Spacer(Modifier.height(22.dp))

            BigButton("开始 · " + tool.minutes + " 分钟") { onStart() }

            Spacer(Modifier.height(14.dp))

            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x22FFFFFF))
                    .padding(12.dp)
            ) {
                Text(
                    "做完还是很难受？不用继续硬撑，往下看一眼「找个人说说话」。",
                    color = Ink3,
                    fontSize = 11.5.sp,
                    lineHeight = 17.sp
                )
            }

            Spacer(Modifier.height(12.dp))

            CrisisNote()

            Spacer(Modifier.height(12.dp))
            Text(
                "开声音跟着做会更容易。呼吸的提示语是录好的离线语音，不需要联网。",
                color = Ink3,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
            Spacer(Modifier.height(26.dp))
        }
    }
}

@Composable
private fun SoftSection(title: String, tint: Color, body: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Card)
            .border(1.dp, CardEdge, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(tint)
                )
                Spacer(Modifier.width(8.dp))
                Text(title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            body()
        }
    }
}

/* ---------------- 练习 ---------------- */

@Composable
private fun RunScreen(
    tool: Tool,
    voice: VoicePlayer,
    tts: Speaker,
    ttsReady: Boolean,
    voiceOn: Boolean,
    onVoice: () -> Unit,
    stats: KitStats,
    haptics: Boolean,
    onHaptics: () -> Unit,
    onDone: () -> Unit
) {
    var finished by remember { mutableStateOf(false) }
    var askHard by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        AmbientBg(tint = Peach, tint2 = Mint)
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 22.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    tool.name,
                    color = WarmDeep,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SmallPill(if (haptics) "震动开" else "震动关") { onHaptics() }
                    Spacer(Modifier.width(8.dp))
                    VoicePill(voiceOn, onVoice)
                }
            }
            Text(
                if (voiceOn) "跟着声音做，可以不看屏幕" else "跟着画面做",
                color = Ink3,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 5.dp)
            )

            Spacer(Modifier.height(12.dp))

            when (tool.kind) {
                Kind.BREATH -> BreathRun(tool, voice, haptics, { finished = true }, Modifier.weight(1f))
                Kind.STEP -> StepRun(tool, voice, tts, ttsReady, { finished = true }, Modifier.weight(1f))
                Kind.TIMER -> TimerRun(tool, voice, { finished = true }, Modifier.weight(1f))
                Kind.WRITE -> WriteRun(tool, voice, { finished = true }, Modifier.weight(1f))
            }
        }

        if (finished) {
            FinishPanel(
                tool = tool,
                stats = stats,
                onVerdict = { v ->
                    stats.mark(tool.id, v)
                    if (v == "bad") {
                        askHard = true
                    } else {
                        onDone()
                    }
                }
            )
        }

        if (askHard) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color(0xF2FFFDF6))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column {
                    Text("刚才那样也没关系", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "有些难受不是靠一次练习能过去的，也不是你没做对。",
                        color = Ink2,
                        fontSize = 13.sp,
                        lineHeight = 21.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFFFFDF6))
                            .padding(14.dp)
                    ) {
                        Text(
                            "现在先做这一件：站起来，走到窗边，看看外面有没有灯亮着。",
                            color = Color(0xFF8A5A38),
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    CrisisNote()
                    Spacer(Modifier.height(16.dp))
                    BigButton("今天就到这里") { onDone() }
                }
            }
        }
    }
}

@Composable
private fun FinishPanel(tool: Tool, stats: KitStats, onVerdict: (String) -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xF2FFFDF6))
            .padding(22.dp),
        contentAlignment = Alignment.Center
    ) {
        Column {
            Text("做完了。", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "现在比刚才好一点点吗？",
                color = Ink2,
                fontSize = 14.sp,
                lineHeight = 22.sp
            )
            Spacer(Modifier.height(20.dp))
            BigButton("好一些了") { onVerdict("good") }
            Spacer(Modifier.height(10.dp))
            GhostButton("差不多，没什么变化") { onVerdict("mid") }
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFF0EBFF))
                    .clickable { onVerdict("bad") }
                    .padding(vertical = 15.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("比刚才更难受了", color = Color(0xFF4B3C7A), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "如果做完没什么感觉，很正常。这些方法对人不对症，没用不代表你有问题，只代表这个不适合你。",
                color = Ink3,
                fontSize = 11.sp,
                lineHeight = 17.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "没做完也可以，做到一半停下来也算做过了。",
                color = Ink3,
                fontSize = 11.sp,
                lineHeight = 17.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (stats.enabled) "刚才的选择只记在这台手机上，用来下次帮你挑方法。"
                else "什么都没记录。不想回答也可以直接退出。",
                color = Ink3,
                fontSize = 11.sp,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
private fun BreathRun(
    tool: Tool,
    voice: VoicePlayer,
    haptics: Boolean,
    onDone: () -> Unit,
    modifier: Modifier
) {
    val ctx0 = LocalContext.current
    var t by remember { mutableStateOf(0f) }
    val cycle = tool.phases.sumOf { it.seconds }.toFloat()
    val total = (cycle * tool.rounds).toFloat()

    LaunchedEffect(Unit) {
        var acc = 0f
        while (acc < total) {
            delay(40)
            acc += 0.04f
            t = acc
        }
        voice.play("done")
        onDone()
    }

    var label = ""
    var kind = "rest"
    var sub = 0f
    var idx = 0
    var secLeft = 0
    run {
        val inC = t % cycle
        var a = 0f
        var i = 0
        for (p in tool.phases) {
            if (inC < a + p.seconds) {
                label = p.label
                kind = p.kind
                sub = (inC - a) / p.seconds.toFloat()
                secLeft = (p.seconds - (inC - a)).toInt() + 1
                idx = i
                break
            }
            a += p.seconds
            i++
        }
    }

    // 每个相位、每一轮都只发一次；相位切换时打断上一条
    val roundIdx = (t / cycle).toInt()
    LaunchedEffect(idx, roundIdx) {
        if (label.isNotBlank()) {
            voice.play(VoicePlayer.keyForLabel(label, kind))
            if (haptics) Buzz.tap(ctx0)
        }
    }

    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val tint = when (kind) {
            "in" -> Peach
            "out" -> Mint
            else -> Gold
        }

        BreathVisual(
            scale = when (kind) {
                "in" -> 0.58f + 0.42f * sub
                "out" -> 1.0f - 0.42f * sub
                else -> 1.0f
            },
            progress = sub,
            phase = label,
            seconds = secLeft,
            round = (t / cycle).toInt() + 1,
            rounds = tool.rounds,
            tint = tint
        )

        Spacer(Modifier.height(22.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            tool.phases.forEach { p ->
                val active = p.label == label
                Box(
                    Modifier
                        .clip(RoundedCornerShape(30.dp))
                        .background(if (active) tint.copy(alpha = 0.85f) else Color(0x33FFFFFF))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        p.label,
                        color = if (active) Color.White else Color(0xFF6E6E6E),
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0x40FFFFFF))
                .padding(14.dp)
        ) {
            Text(
                tool.coach,
                color = Color(0xFF6E6E6E),
                fontSize = 13.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(14.dp))

        RoundRow((t / cycle).toInt(), tool.rounds)
    }
}

/**
 * 呼吸可视化：多层柔和圆环 + 呼吸涨缩 + 相位进度弧 + 环绕光点。
 * 全部用 Compose Canvas 画，没有自绘 View。
 */
@Composable
private fun BreathVisual(
    scale: Float,
    progress: Float,
    phase: String,
    seconds: Int,
    round: Int,
    rounds: Int,
    tint: Color
) {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(280.dp)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val base = size.minDimension / 2f

            // 外圈柔光：三层不同透明度，随呼吸一起放大
            val r1 = base * (0.55f + 0.42f * scale)
            drawCircle(tint.copy(alpha = 0.10f), r1, c)
            drawCircle(tint.copy(alpha = 0.14f), r1 * 0.82f, c)
            drawCircle(tint.copy(alpha = 0.20f), r1 * 0.62f, c)

            // 主球：渐变感用三层叠加模拟
            drawCircle(Color(0xFFFFFDF6).copy(alpha = 0.92f), r1 * 0.44f, c)
            drawCircle(tint.copy(alpha = 0.28f), r1 * 0.34f, c)
            drawCircle(Color(0xFFFFFFFF).copy(alpha = 0.55f), r1 * 0.20f, c)

            // 相位进度弧
            drawArc(
                color = tint.copy(alpha = 0.55f),
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(c.x - base * 0.96f, c.y - base * 0.96f),
                size = Size(base * 1.92f, base * 1.92f),
                style = DrawStroke(width = 4f)
            )

            // 环绕的呼吸光点
            val n = 10
            for (i in 0 until n) {
                val ang = (Math.PI.toFloat() * 2f / n) * i + scale * 0.9f
                val rr = base * (0.86f + 0.10f * scale)
                val x = c.x + cos(ang) * rr
                val y = c.y + sin(ang) * rr
                drawCircle(tint.copy(alpha = 0.45f), 3.4f, Offset(x, y))
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(phase, color = WarmDeep, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(
                "" + seconds + " 秒",
                color = Color(0xFF6E6E6E),
                fontSize = 14.sp
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "第 " + round + " / " + rounds + " 轮",
                color = Ink3,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun RoundRow(done: Int, total: Int) {
    Row {
        repeat(total) { i ->
            Box(
                Modifier
                    .padding(end = 4.dp)
                    .size(width = 16.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (i <= done) Peach else Color(0x22C9BFF0))
            )
        }
    }
}

@Composable
private fun StepRun(
    tool: Tool,
    voice: VoicePlayer,
    tts: Speaker,
    ttsReady: Boolean,
    onDone: () -> Unit,
    modifier: Modifier
) {
    var idx by remember { mutableIntStateOf(0) }
    var left by remember { mutableIntStateOf(tool.stepSeconds) }
    val step = tool.steps.getOrNull(idx) ?: ""

    LaunchedEffect(idx) {
        val s = tool.steps.getOrNull(idx) ?: return@LaunchedEffect
        if (ttsReady) {
            voice.stop()
            tts.stop()
            tts.speak("第 " + (idx + 1) + " 步。" + s)
        }
        if (tool.stepSeconds > 0) {
            left = tool.stepSeconds
            while (left > 0) {
                delay(1000)
                left -= 1
            }
            if (idx < tool.steps.size - 1) {
                idx += 1
            } else {
                voice.play("done")
                onDone()
            }
        }
    }

    Column(modifier, verticalArrangement = Arrangement.Center) {
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Card)
                .border(1.dp, CardEdge, RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Column {
                Text(
                    "第 " + (idx + 1) + " / " + tool.steps.size + " 步",
                    color = Peach,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    step,
                    color = Ink,
                    fontSize = 19.sp,
                    lineHeight = 30.sp
                )
                if (tool.stepSeconds > 0) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "" + left + " 秒",
                        color = Mint,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
            repeat(tool.steps.size) { i ->
                Box(
                    Modifier
                        .padding(end = 4.dp)
                        .size(width = 8.dp, height = 8.dp)
                        .clip(CircleShape)
                        .background(if (i <= idx) Peach else Color(0x22C9BFF0))
                )
            }
        }
    }

    Spacer(Modifier.height(14.dp))

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        GhostButton("结束", Modifier.weight(1f)) {
            voice.stop()
            onDone()
        }
        if (tool.stepSeconds == 0) {
            BigButton(
                if (idx < tool.steps.size - 1) "下一项" else "完成",
                Modifier.weight(1.5f)
            ) {
                voice.stop()
                tts.stop()
                if (idx < tool.steps.size - 1) {
                    idx += 1
                } else {
                    voice.play("done")
                    onDone()
                }
            }
        }
    }
}

@Composable
private fun TimerRun(tool: Tool, voice: VoicePlayer, onDone: () -> Unit, modifier: Modifier) {
    var left by remember { mutableIntStateOf(tool.timerSeconds) }

    LaunchedEffect(Unit) {
        var i = 0
        while (left > 0) {
            delay(1000)
            left -= 1
            if (left % 55 == 0 && left > 8) {
                voice.play(VoicePlayer.COMFORT[i % VoicePlayer.COMFORT.size])
                i++
            }
        }
        voice.play("done")
    }

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(contentAlignment = Alignment.Center) {
            val frac = left.toFloat() / tool.timerSeconds.toFloat()
            Canvas(Modifier.size(220.dp)) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val base = size.minDimension / 2f
                drawCircle(Peach.copy(alpha = 0.10f), base * 0.92f, c)
                drawCircle(Color(0xFFFFFFFF).copy(alpha = 0.75f), base * 0.70f, c)
                drawArc(
                    color = Peach.copy(alpha = 0.55f),
                    startAngle = -90f,
                    sweepAngle = 360f * frac,
                    useCenter = false,
                    topLeft = Offset(c.x - base * 0.80f, c.y - base * 0.80f),
                    size = Size(base * 1.60f, base * 1.60f),
                    style = DrawStroke(width = 6f)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val m = left / 60
                val s = left % 60
                val txt = "$m:" + (if (s < 10) "0$s" else "$s")
                Text(txt, color = WarmDeep, fontSize = 42.sp, fontWeight = FontWeight.Bold)
                Text("慢慢来", color = Ink3, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(24.dp))

        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0x40FFFFFF))
                .padding(16.dp)
        ) {
            Text(
                tool.coach,
                color = Color(0xFF6E6E6E),
                fontSize = 14.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    Spacer(Modifier.height(14.dp))
    GhostButton("结束", Modifier.fillMaxWidth()) {
        voice.stop()
        onDone()
    }
}

@Composable
private fun WriteRun(tool: Tool, voice: VoicePlayer, onDone: () -> Unit, modifier: Modifier) {
    var left by remember { mutableIntStateOf(tool.timerSeconds) }
    var text by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        voice.play("start")
        while (left > 0) {
            delay(1000)
            left -= 1
            if (left == tool.timerSeconds / 2) voice.play("c3")
            if (left == 60) voice.play("c1")
        }
        voice.play("done")
    }

    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "还剩 " + (left / 60) + " 分 " + (left % 60) + " 秒",
                color = Peach,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            Text("不保存", color = Ink3, fontSize = 11.sp)
        }
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(22.dp))
                .background(Card)
                .border(1.dp, CardEdge, RoundedCornerShape(22.dp))
                .padding(18.dp)
        ) {
            if (text.isBlank()) {
                Text(tool.prompt, color = Ink3, fontSize = 13.sp, lineHeight = 21.sp)
            }
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                textStyle = TextStyle(color = Ink, fontSize = 15.sp, lineHeight = 25.sp),
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    Spacer(Modifier.height(14.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        GhostButton("结束", Modifier.weight(1f)) {
            voice.stop()
            text = ""
            onDone()
        }
        BigButton("写完了", Modifier.weight(1.5f)) {
            voice.play("done")
            text = ""
            onDone()
        }
    }
}

/* ---------------- 小组件 ---------------- */

private fun tagEmoji(tag: String): String = when (tag) {
    "呼吸" -> "🌬️"
    "身体" -> "🌿"
    "身体刹车" -> "🧊"
    "拉回当下" -> "🖐️"
    "认知" -> "💭"
    "表达" -> "✍️"
    "行为" -> "🚶"
    "愤怒" -> "⏳"
    "入睡" -> "🌙"
    else -> "🫧"
}

@Composable
private fun VoicePill(on: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(30.dp))
            .background(if (on) Peach.copy(alpha = 0.18f) else Color(0x22000000))
            .border(1.dp, if (on) Peach.copy(alpha = 0.5f) else CardEdge, RoundedCornerShape(30.dp))
            .clickable { onClick() }
            .padding(horizontal = 13.dp, vertical = 7.dp)
    ) {
        Text(
            if (on) "♪ 声音开" else "声音关",
            color = if (on) Color(0xFF6B52C9) else Ink3,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SmallPill(text: String, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(30.dp))
            .background(Card)
            .border(1.dp, CardEdge, RoundedCornerShape(30.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(text, color = Ink2, fontSize = 12.sp)
    }
}

@Composable
private fun TinyTag(text: String) {
    Box(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFF5F2FB))
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(text, color = Color(0xFF9A7768), fontSize = 11.sp)
    }
}

@Composable
private fun BigButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(100.dp), ambientColor = Color(0x337C5CFF), spotColor = Color(0x337C5CFF))
            .clip(RoundedCornerShape(100.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF8B6CFF), Color(0xFFA98BFF))))
            .clickable { onClick() }
            .padding(vertical = 17.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun GhostButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0x40FFFFFF))
            .border(1.dp, CardEdge, RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(vertical = 15.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Ink2, fontSize = 14.sp)
    }
}


/* ---------------- 更多状态 ---------------- */

@Composable
private fun MoreStatesScreen(onBack: () -> Unit, onPick: (String) -> Unit) {
    WarmPage {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "更多状态",
                    color = Ink,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                SmallPill("返回") { onBack() }
            }
            Text(
                "这几种不急，但一直放着也会累。",
                color = Ink2,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(Modifier.height(18.dp))

            val list = Kit.secondary.map { Kit.state(it) }
            list.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { s ->
                        StateTile(s, Modifier.weight(1f)) { onPick(s.id) }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "还是选不出来？回首页点「说不上来」，用三个问题定。",
                color = Ink3,
                fontSize = 11.sp,
                lineHeight = 17.sp
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

/* ---------------- 陪别人 ---------------- */

@Composable
private fun FriendScreen(onBack: () -> Unit, onCall: () -> Unit, onSelfPanic: () -> Unit) {
    WarmPage {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "不是我，是我朋友",
                    color = Ink,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                SmallPill("返回") { onBack() }
            }
            Text(
                "他发消息说撑不住了。你不知道说什么，这很正常。",
                color = Ink2,
                fontSize = 12.sp,
                lineHeight = 19.sp,
                modifier = Modifier.padding(top = 6.dp)
            )

            Spacer(Modifier.height(18.dp))

            FriendSection("现在可以说什么", Color(0xFF5FBEA6)) {
                listOf(
                    "「我在。」——先给存在感，不用急着解决问题。",
                    "「你想让我听着，还是想让我帮你想办法？」——给他选择权。",
                    "「这事很难受，能撑到现在已经很不容易了。」",
                    "「我今晚有空，要不要打个电话？」——具体，比「有事找我」有效。"
                )
            }

            Spacer(Modifier.height(12.dp))

            FriendSection("千万不要说什么", Color(0xFFA98BFF)) {
                listOf(
                    "「想开点」「别想太多」——等于否定他的感受。",
                    "「这有什么大不了的」「我比你还惨」——把他推远。",
                    "「你就是不够努力/太脆弱」——任何归因于性格的话。",
                    "不要急着给建议、不要承诺你做不到的事（比如「我保证会好」）。"
                )
            }

            Spacer(Modifier.height(12.dp))

            FriendSection("什么时候必须找专业的人", Color(0xFF9A8FD1)) {
                listOf(
                    "他说了具体的时间、地点、方法——不要自己扛，立刻联系他家人或直接打 120。",
                    "他开始送东西、交代后事、突然异常平静。",
                    "他喝了酒、独居、最近刚失去重要的人，同时说了「不想活了」。",
                    "你自己也撑不住了——这不代表你失败，代表该加人了。"
                )
            }

            Spacer(Modifier.height(16.dp))

            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFF4F1FF))
                    .padding(16.dp)
            ) {
                Column {
                    Text("紧急时可以打的电话", color = Color(0xFF2F6B57), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "全国心理援助热线 12356（24 小时·免费）\n有人正在自伤或自杀，立刻拨 120。",
                        color = Color(0xFF4E7C6B),
                        fontSize = 12.sp,
                        lineHeight = 19.sp
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            BigButton("我要帮他打这个电话") { onCall() }
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFFFFFF))
                    .border(1.dp, CardEdge, RoundedCornerShape(16.dp))
                    .clickable { onSelfPanic() }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("我自己也撑不住了，先救我自己", color = Color(0xFF6B52C9), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FriendSection(title: String, tint: Color, lines: () -> List<String>) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Card)
            .border(1.dp, CardEdge, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(tint))
                Spacer(Modifier.width(8.dp))
                Text(title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            lines().forEach { l ->
                Text(l, color = Ink2, fontSize = 13.sp, lineHeight = 20.sp, modifier = Modifier.padding(bottom = 6.dp))
            }
        }
    }
}

/* ---------------- 我的工具箱（可选本地统计） ---------------- */

@Composable
fun StatsCard(stats: KitStats) {
    var on by remember { mutableStateOf(stats.enabled) }
    var tick by remember { mutableIntStateOf(0) }
    val ranking = remember(tick, on) { if (on) stats.ranking() else emptyList() }

    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Card)
            .border(1.dp, CardEdge, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("我的工具箱", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "记录哪种方法对你管用。只存在这台手机上，不上传，随时可清空。",
                        color = Ink3,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(30.dp))
                        .background(if (on) Peach.copy(alpha = 0.18f) else Color(0x22000000))
                        .border(1.dp, if (on) Peach.copy(alpha = 0.5f) else CardEdge, RoundedCornerShape(30.dp))
                        .clickable {
                            on = !on
                            stats.enabled = on
                            tick++
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        if (on) "已开启" else "默认关闭",
                        color = if (on) Color(0xFF6B52C9) else Ink3,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (on && ranking.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                ranking.take(3).forEach { r ->
                    val t = Kit.tool(r.first)
                    val pct = if (r.third == 0) 0 else (r.second * 100) / r.third
                    Row(Modifier.padding(vertical = 3.dp)) {
                        Text(t.name, color = Ink2, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Text("管用 " + pct + "%（" + r.second + "/" + r.third + "）", color = Mint, fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "清空记录",
                    color = Ink3,
                    fontSize = 11.sp,
                    modifier = Modifier.clickable {
                        stats.clear()
                        tick++
                    }
                )
            } else if (on) {
                Spacer(Modifier.height(10.dp))
                Text("做完第一个练习后，这里会开始攒你的数据。", color = Ink3, fontSize = 11.sp)
            }
        }
    }
}
