package app.vplusstudio.kanjilink.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.semantics.text
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.LocalTextStyle
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.vplusstudio.kanjilink.R
import app.vplusstudio.kanjilink.data.AppLanguage
import app.vplusstudio.kanjilink.data.Kanji
import app.vplusstudio.kanjilink.data.Study
import app.vplusstudio.kanjilink.work.KanjiRenderer

/** Bundled kanji fonts (SIL OFL 1.1): Noto Sans JP (default) and Noto Serif JP. */
private val SansKanji = FontFamily(Font(R.font.noto_sans_jp_bold, FontWeight.Bold))
private val SerifKanji = FontFamily(Font(R.font.noto_serif_jp_bold, FontWeight.Bold))
val KanjiStyleNames = listOf("Sans", "Serif")

/** The chosen kanji style, shared by every screen (set from Prefs in MainActivity). */
object KanjiFontState {
    var style by androidx.compose.runtime.mutableIntStateOf(0)
}

/** Japanese glyph shapes for kana, whatever the phone's language. */
private val JaStyle = TextStyle(localeList = LocaleList("ja"))
/** The app mark always uses the serif 字, like the launcher icon. */
private val MarkStyle = TextStyle(fontFamily = SerifKanji, fontWeight = FontWeight.Bold, localeList = LocaleList("ja"))

private fun kanjiStyle(style: Int = KanjiFontState.style) =
    TextStyle(fontFamily = if (style == 1) SerifKanji else SansKanji, fontWeight = FontWeight.Bold, localeList = LocaleList("ja"))

private val CardShape = RoundedCornerShape(24.dp)

/** The app's mark: the launcher icon (red square, 字) at any size. */
@Composable
fun AppMark(size: Dp) {
    Box(
        Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        Text("字", style = MarkStyle.copy(fontSize = (size.value * 0.56f).sp, lineHeight = (size.value * 0.6f).sp), color = Paper)
    }
}

@Composable
fun Page(
    title: String,
    onBack: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    IconButton(onClick = onBack) { Icon(painterResource(R.drawable.ic_back), contentDescription = stringResource(R.string.cd_back)) }
                    Spacer(Modifier.width(4.dp))
                } else {
                    AppMark(32.dp)
                    Spacer(Modifier.width(12.dp))
                }
                Text(
                    title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                action?.invoke()
            }
            Spacer(Modifier.height(12.dp))
            content()
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Panel(modifier: Modifier = Modifier, tinted: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = if (tinted) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
        ),
        border = if (tinted) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) { Column(Modifier.padding(20.dp), content = content) }
}

@Composable
private fun LevelPill(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    )
}

@Composable
fun KanjiCard(k: Kanji, reveal: Boolean = true) {
    Panel {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            LevelPill("JLPT N${k.level} · " + pluralStringResource(R.plurals.strokes, k.strokes, k.strokes))
            Text(
                k.char,
                style = kanjiStyle().copy(fontSize = 132.sp, lineHeight = 150.sp),
                modifier = Modifier.padding(vertical = 8.dp),
            )
            if (!reveal) {
                Text(
                    stringResource(R.string.card_question),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            } else {
                Text(
                    k.localMeanings.take(4).joinToString(", "),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(12.dp))
                ReadingRow("On", k.on, k.onRomaji)
                ReadingRow("Kun", k.kun, k.kunRomaji)
                ListenRow(k)
                Examples(k)
            }
        }
    }
}

/** Speaker button for the readings, or a way to get a Japanese voice. Hidden where no speaker is provided. */
@Composable
private fun ListenRow(k: Kanji) {
    val speaker = LocalSpeaker.current ?: return
    val context = androidx.compose.ui.platform.LocalContext.current
    when (speaker.state) {
        Speaker.State.Ready -> {
            val parts = Speaker.listenParts(k.on, k.kun)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(onClick = { speaker.speakAll(parts) }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(painterResource(R.drawable.ic_volume), contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.cd_listen))
                }
            }
        }
        Speaker.State.NoVoice -> TextButton(onClick = { speaker.installVoice(context) }) {
            Text(stringResource(R.string.install_voice), textAlign = TextAlign.Center)
        }
        Speaker.State.Loading -> Unit
    }
}

/** Up to three common words with the kanji; tapping one reads it aloud when a Japanese voice exists. */
@Composable
private fun Examples(k: Kanji) {
    if (k.examples.isEmpty()) return
    val speaker = LocalSpeaker.current?.takeIf { it.state == Speaker.State.Ready }
    Spacer(Modifier.height(12.dp))
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Spacer(Modifier.height(12.dp))
    Text(
        stringResource(R.string.examples).uppercase(),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.fillMaxWidth(),
    )
    k.examples.forEach { ex ->
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .then(if (speaker != null) Modifier.clickable { speaker.speak(ex.reading) } else Modifier)
                .heightIn(min = 48.dp)
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "${ex.word}  ${ex.reading} ${ex.romaji}",
                    style = JaStyle.merge(MaterialTheme.typography.bodyLarge),
                    fontWeight = FontWeight.Bold,
                )
                Text(ex.localMeaning, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (speaker != null) {
                Icon(
                    painterResource(R.drawable.ic_volume),
                    contentDescription = stringResource(R.string.cd_listen),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 8.dp).size(20.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReadingRow(label: String, kana: List<String>, romaji: List<String>) {
    if (kana.isEmpty()) return
    // Tapping one reading says just that reading, when a Japanese voice exists.
    val speaker = LocalSpeaker.current?.takeIf { it.state == Speaker.State.Ready }
    val listen = stringResource(R.string.cd_listen)
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            label.uppercase(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(48.dp).padding(top = 4.dp),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            kana.take(4).forEachIndexed { i, r ->
                // Non-breaking space keeps the kana and its romaji on one line.
                Text(
                    "$r ${romaji[i]}",
                    style = JaStyle.merge(MaterialTheme.typography.bodyLarge),
                    color = if (speaker != null) MaterialTheme.colorScheme.primary else Color.Unspecified,
                    softWrap = false,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .then(
                            if (speaker != null) {
                                Modifier.clickable(onClickLabel = listen) { speaker.speak(Speaker.spoken(r)) }
                            } else Modifier,
                        )
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                )
            }
        }
    }
}

/** Each button says when this kanji comes back, so the choice is clear. */
@Composable
fun AnswerButtons(preview: Pair<String, String>, onAgain: () -> Unit, onKnow: () -> Unit) {
    // Same height for both, and a moderate corner: a fully rounded button that grows to 3-4 lines looks like a circle.
    val shape = RoundedCornerShape(24.dp)
    val padding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(onClick = onAgain, shape = shape, contentPadding = padding, modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 64.dp)) {
            ButtonLabel(stringResource(R.string.again), stringResource(R.string.in_time, preview.first))
        }
        Button(onClick = onKnow, shape = shape, contentPadding = padding, modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 64.dp)) {
            ButtonLabel(stringResource(R.string.know_it), stringResource(R.string.in_time, preview.second))
        }
    }
}

@Composable
private fun ButtonLabel(title: String, caption: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FitText(title, LocalTextStyle.current.copy(fontWeight = FontWeight.Bold), maxLines = 2)
        FitText(caption, MaterialTheme.typography.labelSmall, maxLines = 2)
    }
}

/**
 * Centred text that shrinks (down to 60%) until every word fits on a line and the text fits in [maxLines],
 * so long words in some languages and large system fonts are neither cut nor broken mid-word.
 * A plain Layout (not BoxWithConstraints), so it also works inside IntrinsicSize rows.
 */
@Composable
fun FitText(text: String, style: TextStyle, maxLines: Int, modifier: Modifier = Modifier, color: Color = Color.Unspecified) {
    val measurer = rememberTextMeasurer()
    val ink = color.takeOrElse { style.color.takeOrElse { LocalContentColor.current } }
    val base = style.copy(textAlign = TextAlign.Center)
    var laid by remember { mutableStateOf<TextLayoutResult?>(null) }
    Layout(
        content = {},
        modifier = modifier
            .semantics { this.text = AnnotatedString(text) }
            .drawBehind {
                // The measured text can be narrower than this box: draw it centered, like a centered Text would be.
                laid?.let { drawText(it, color = ink, topLeft = Offset(((size.width - it.size.width) / 2f).coerceAtLeast(0f), 0f)) }
            },
    ) { _, c ->
        val result = fitText(measurer, text, base, maxLines, c.maxWidth)
        laid = result
        val w = if (c.hasBoundedWidth) c.maxWidth else result.size.width
        layout(w.coerceAtLeast(c.minWidth), result.size.height.coerceIn(c.minHeight, c.maxHeight)) {}
    }
}

private fun fitText(measurer: TextMeasurer, text: String, style: TextStyle, maxLines: Int, maxW: Int): TextLayoutResult {
    val bounded = maxW != Constraints.Infinity
    val limits = if (bounded) Constraints(maxWidth = maxW) else Constraints()
    fun measure(s: TextStyle) = measurer.measure(text, s, overflow = TextOverflow.Ellipsis, maxLines = maxLines, constraints = limits)
    if (!bounded || !style.fontSize.isSp) return measure(style)
    val words = text.split(' ', '\u00A0').filter { it.isNotEmpty() }
    val baseSize = style.fontSize.value
    var size = baseSize
    while (true) {
        val scale = size / baseSize
        val s = style.copy(fontSize = size.sp, lineHeight = if (style.lineHeight.isSp) (style.lineHeight.value * scale).sp else style.lineHeight)
        val wordsFit = words.all { measurer.measure(it, s, softWrap = false, maxLines = 1).size.width <= maxW }
        val result = measure(s)
        if ((wordsFit && !result.hasVisualOverflow) || size <= baseSize * 0.6f) return result
        size *= 0.92f
    }
}

/** For kanji seen before: try to remember first, then reveal and answer. */
@Composable
fun RevealOrAnswer(revealed: Boolean, preview: Pair<String, String>, onReveal: () -> Unit, onAnswer: (Boolean) -> Unit) {
    if (revealed) {
        AnswerButtons(preview, onAgain = { onAnswer(false) }, onKnow = { onAnswer(true) })
    } else {
        Button(onClick = onReveal, modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)) {
            ButtonLabel(stringResource(R.string.show_meaning), stringResource(R.string.do_you_remember))
        }
    }
}

@Composable
fun Onboarding(isPro: Boolean = false, onUpgrade: () -> Unit = {}, onStart: (level: Int, perDay: Int) -> Unit) {
    val level = remember { mutableIntStateOf(5) }
    val perDay = remember { mutableIntStateOf(5) }
    Page("Kanjilink") {
        Spacer(Modifier.height(8.dp))
        AppMark(72.dp)
        Spacer(Modifier.height(20.dp))
        Text(
            stringResource(R.string.onboarding_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.onboarding_body),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        Panel {
            Text(stringResource(R.string.start_at), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            ChipRow(listOf(5, 4, 3, 2, 1), level.intValue, { "N$it" }) {
                level.intValue = it
            }
            Text(
                stringResource(if (isPro) R.string.onboarding_hint_pro else R.string.onboarding_hint_free),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(20.dp))
            Text(stringResource(R.string.new_per_day), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            ChipRow(listOf(3, 5, 10, 15), perDay.intValue, { "$it" }) { perDay.intValue = it }
        }
        Spacer(Modifier.height(24.dp))
        Button(onClick = { onStart(level.intValue, perDay.intValue) }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text(stringResource(R.string.start_learning), fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.no_account),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Wraps to a new line when chips do not fit (large system font sizes). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChipRow(
    values: List<Int>,
    selected: Int,
    label: (Int) -> String,
    locked: (Int) -> Boolean = { false },
    onLocked: () -> Unit = {},
    onSelect: (Int) -> Unit,
) {
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        values.forEach { v ->
            val isLocked = locked(v)
            FilterChip(
                selected = v == selected,
                onClick = { if (isLocked) onLocked() else onSelect(v) },
                label = {
                    Text(
                        if (isLocked) "${label(v)} · Pro" else label(v),
                        fontWeight = if (v == selected) FontWeight.Bold else FontWeight.Normal,
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        }
    }
}

@Composable
fun Home(
    current: Kanji,
    stats: Study.Stats,
    lockOn: Boolean,
    revealed: Boolean,
    isNew: Boolean,
    preview: Pair<String, String>,
    onReveal: () -> Unit,
    onAnswer: (Boolean) -> Unit,
    onReview: () -> Unit,
    onSettings: () -> Unit,
    onLockToggle: (Boolean) -> Unit,
    isPro: Boolean = true,
    freeLevelDone: Boolean = false,
    onUpgrade: () -> Unit = {},
) {
    Page(
        "Kanjilink",
        action = {
            IconButton(onClick = onSettings) { Icon(painterResource(R.drawable.ic_settings), contentDescription = stringResource(R.string.cd_settings)) }
        },
    ) {
        Panel(tinted = true) {
            Row(Modifier.fillMaxWidth()) {
                Stat("${stats.streak}", pluralStringResource(R.plurals.day_streak, stats.streak), Modifier.weight(1f))
                Stat("${stats.learned}/${stats.total}", "N${stats.level}", Modifier.weight(1f))
                Stat("${stats.due}", stringResource(R.string.stat_due), Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { if (stats.total == 0) 0f else stats.learned.toFloat() / stats.total },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                trackColor = MaterialTheme.colorScheme.background,
                drawStopIndicator = {},
            )
        }
        Spacer(Modifier.height(16.dp))
        if (isNew) {
            Text(
                stringResource(R.string.new_kanji_label),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
            )
        }
        KanjiCard(current, reveal = revealed)
        Spacer(Modifier.height(16.dp))
        RevealOrAnswer(revealed, preview, onReveal, onAnswer)
        if (stats.due > 0) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onReview, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text(pluralStringResource(R.plurals.review_due, stats.due, stats.due), fontWeight = FontWeight.Bold)
            }
        }
        if (!isPro) {
            Spacer(Modifier.height(20.dp))
            UpgradeCard(freeLevelDone, onUpgrade)
        }
        Spacer(Modifier.height(20.dp))
        Panel(tinted = true) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.lock_title), fontWeight = FontWeight.Bold)
                    Text(
                        stringResource(R.string.lock_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Switch(checked = lockOn, onCheckedChange = onLockToggle)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.widget_tip),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

@Composable
private fun UpgradeCard(freeLevelDone: Boolean, onUpgrade: () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                stringResource(if (freeLevelDone) R.string.upgrade_done else R.string.upgrade_more),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.upgrade_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = onUpgrade, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.see_pro), fontWeight = FontWeight.Bold) }
        }
    }
}

/** The Pro purchase screen. Google Play shows the real price and handles payment, VAT and receipts. */
@Composable
fun Paywall(
    isPro: Boolean,
    price: String?,
    available: Boolean,
    onBuy: () -> Unit,
    onRestore: () -> Unit,
    onBack: () -> Unit,
    onReviewCode: (String) -> Boolean = { false },
) {
    Page("Kanjilink Pro", onBack = onBack) {
        Panel {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                AppMark(64.dp)
                Spacer(Modifier.height(16.dp))
                Text(
                    stringResource(if (isPro) R.string.pro_unlocked_title else R.string.pro_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(16.dp))
            Benefit(stringResource(R.string.benefit_1))
            Benefit(stringResource(R.string.benefit_2))
            Benefit(stringResource(R.string.benefit_3))
            Benefit(stringResource(R.string.benefit_4))
        }
        Spacer(Modifier.height(20.dp))
        if (!isPro) {
            Button(
                onClick = onBuy,
                enabled = available && price != null,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            ) {
                Text(if (price != null) stringResource(R.string.unlock_pro_price, price) else stringResource(R.string.unlock_pro), fontWeight = FontWeight.Bold)
            }
            if (!available || price == null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.purchases_play_only),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onRestore, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.restore), fontWeight = FontWeight.Bold) }
            ReviewCode(onReviewCode)
        } else {
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text(stringResource(R.string.continue_label), fontWeight = FontWeight.Bold) }
        }
    }
}

/** Small "Have a review code?" link that opens a field; for Google Play's app reviewers. */
@Composable
private fun ReviewCode(onReviewCode: (String) -> Boolean) {
    val open = remember { androidx.compose.runtime.mutableStateOf(false) }
    val code = remember { androidx.compose.runtime.mutableStateOf("") }
    val error = remember { androidx.compose.runtime.mutableStateOf(false) }
    if (!open.value) {
        TextButton(onClick = { open.value = true }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.review_code_link), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    Spacer(Modifier.height(8.dp))
    androidx.compose.material3.OutlinedTextField(
        value = code.value,
        onValueChange = { code.value = it; error.value = false },
        label = { Text(stringResource(R.string.review_code)) },
        singleLine = true,
        isError = error.value,
        supportingText = { if (error.value) Text(stringResource(R.string.review_code_invalid)) },
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(8.dp))
    OutlinedButton(
        onClick = { if (!onReviewCode(code.value)) error.value = true },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
    ) { Text(stringResource(R.string.apply_code), fontWeight = FontWeight.Bold) }
}

@Composable
private fun Benefit(text: String) {
    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
        Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp))
        Text(text)
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1)
        // A third of the width: "días seguidos", "pendientes", "jour d'affilée" need 2 lines or a smaller size with large fonts.
        FitText(label, MaterialTheme.typography.bodySmall, maxLines = 2, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun Review(
    k: Kanji?,
    revealed: Boolean,
    remaining: Int,
    preview: Pair<String, String>,
    onReveal: () -> Unit,
    onAnswer: (Boolean) -> Unit,
    onBack: () -> Unit,
    total: Int = remaining,
) {
    Page(stringResource(R.string.review_title), onBack = onBack) {
        if (k == null) {
            Panel {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    AppMark(56.dp)
                    Spacer(Modifier.height(16.dp))
                    Text(stringResource(R.string.all_caught_up), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onBack, modifier = Modifier.heightIn(min = 52.dp)) { Text(stringResource(R.string.done)) }
                }
            }
            return@Page
        }
        val done = (total - remaining).coerceAtLeast(0)
        Row(verticalAlignment = Alignment.CenterVertically) {
            LinearProgressIndicator(
                progress = { if (total == 0) 0f else done.toFloat() / total },
                modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(50)),
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                drawStopIndicator = {},
            )
            Spacer(Modifier.width(12.dp))
            Text(pluralStringResource(R.plurals.left, remaining, remaining), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(16.dp))
        KanjiCard(k, reveal = revealed)
        Spacer(Modifier.height(16.dp))
        RevealOrAnswer(revealed, preview, onReveal, onAnswer)
    }
}

data class SettingsState(
    val notificationsOn: Boolean,
    val intervalHours: Int,
    val quietStart: Int,
    val quietEnd: Int,
    val lockOn: Boolean,
    val theme: Int,
    val startLevel: Int,
    val newPerDay: Int,
    val kanjiStyle: Int = 0,
    val isPro: Boolean = true,
)

@Composable
fun Settings(
    s: SettingsState,
    onChange: (SettingsState) -> Unit,
    onAbout: () -> Unit,
    onBack: () -> Unit,
    onUpgrade: () -> Unit = {},
    language: String = "",
    onLanguage: (String) -> Unit = {},
) {
    Page(stringResource(R.string.settings_title), onBack = onBack) {
        Section(stringResource(R.string.sec_notifications)) {
            ToggleRow(stringResource(R.string.show_notifications), s.notificationsOn) { onChange(s.copy(notificationsOn = it)) }
            Label(stringResource(R.string.new_kanji_every))
            val hours = stringResource(R.string.hours_short)
            ChipRow(listOf(1, 2, 3, 4, 6), s.intervalHours, { hours.format(it) }) { onChange(s.copy(intervalHours = it)) }
            Label(stringResource(R.string.quiet_hours))
            val from = stringResource(R.string.from)
            val to = stringResource(R.string.to)
            // Both rows get the width of the wider label, so the two hour pickers line up.
            val measurer = rememberTextMeasurer()
            val style = LocalTextStyle.current
            val labelWidth = with(LocalDensity.current) {
                maxOf(measurer.measure(from, style).size.width, measurer.measure(to, style).size.width).toDp()
            }.coerceAtLeast(56.dp)
            HourStepper(from, labelWidth, s.quietStart) { onChange(s.copy(quietStart = it)) }
            HourStepper(to, labelWidth, s.quietEnd) { onChange(s.copy(quietEnd = it)) }
        }
        Section(stringResource(R.string.sec_lock)) {
            ToggleRow(stringResource(R.string.lock_toggle), s.lockOn) { onChange(s.copy(lockOn = it)) }
            Label(stringResource(R.string.style))
            val paletteNames = stringArrayResource(R.array.palette_names)
            ChipRow(KanjiRenderer.paletteNames.indices.toList(), s.theme, { paletteNames.getOrElse(it) { KanjiRenderer.paletteNames[it] } }) {
                onChange(s.copy(theme = it))
            }
            Text(
                stringResource(R.string.lock_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Section(stringResource(R.string.sec_kanji_style)) {
            Text(
                stringResource(R.string.kanji_style_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KanjiStyleNames.forEachIndexed { i, name -> StyleOption(name, i, selected = s.kanjiStyle == i, Modifier.weight(1f)) { onChange(s.copy(kanjiStyle = i)) } }
            }
        }
        Section(stringResource(R.string.sec_study)) {
            Label(stringResource(R.string.path_starts))
            ChipRow(listOf(5, 4, 3, 2, 1), s.startLevel, { "N$it" }) {
                onChange(s.copy(startLevel = it))
            }
            Label(stringResource(R.string.new_per_day))
            ChipRow(listOf(3, 5, 10, 15), s.newPerDay, { "$it" }) { onChange(s.copy(newPerDay = it)) }
        }
        Section(stringResource(R.string.sec_language)) {
            val phone = stringResource(R.string.lang_phone)
            val tags = AppLanguage.TAGS
            ChipRow(tags.indices.toList(), tags.indexOf(language).coerceAtLeast(0), { i ->
                AppLanguage.NATIVE_NAMES[tags[i]] ?: phone
            }) { i -> if (tags[i] != language) onLanguage(tags[i]) }
        }
        Section(stringResource(R.string.sec_about)) {
            if (!s.isPro) TextButton(onClick = onUpgrade) { Text("Kanjilink Pro", fontWeight = FontWeight.Bold) }
            TextButton(onClick = onAbout) { Text(stringResource(R.string.sources), fontWeight = FontWeight.Bold) }
        }
    }
}

/** A tappable sample: 国 in the style, with its name. */
@Composable
private fun StyleOption(name: String, style: Int, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    androidx.compose.material3.Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) colors.secondaryContainer else colors.surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant),
    ) {
        Column(Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("国学", style = kanjiStyle(style).copy(fontSize = 34.sp, lineHeight = 40.sp))
            Text(name, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Text(
        title.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 8.dp),
    )
    Panel(content = content)
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun Label(text: String) {
    Spacer(Modifier.height(12.dp))
    Text(text, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), fontWeight = FontWeight.Medium)
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

/** "From  –  22:00  +". On a narrow screen the buttons move under the label instead of being squeezed. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HourStepper(label: String, labelWidth: Dp, hour: Int, onChange: (Int) -> Unit) {
    val pad = androidx.compose.foundation.layout.PaddingValues(0.dp)
    FlowRow(
        Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.width(labelWidth), softWrap = false)
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { onChange((hour + 23) % 24) }, modifier = Modifier.size(48.dp), contentPadding = pad) {
                Text("–", fontWeight = FontWeight.Bold)
            }
            Text("%02d:00".format(hour), fontWeight = FontWeight.Bold, softWrap = false, modifier = Modifier.padding(horizontal = 10.dp))
            OutlinedButton(onClick = { onChange((hour + 1) % 24) }, modifier = Modifier.size(48.dp), contentPadding = pad) {
                Text("+", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun About(dataVersion: String, appVersion: String, onBack: () -> Unit) {
    val uri = LocalUriHandler.current
    Page(stringResource(R.string.sources), onBack = onBack) {
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppMark(44.dp)
                Spacer(Modifier.width(12.dp))
                Text("Kanjilink $appVersion", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.privacy_line))
            LinkButton(stringResource(R.string.privacy_policy)) { uri.openUri("https://kanjilink.vplusstudio.app/privacy") }
            LinkButton(stringResource(R.string.terms)) { uri.openUri("https://kanjilink.vplusstudio.app/terms") }
        }
        Spacer(Modifier.height(16.dp))
        Panel {
            Text(stringResource(R.string.kanjidic_notice, dataVersion))
            LinkButton("KANJIDIC Project") { uri.openUri("https://www.edrdg.org/wiki/index.php/KANJIDIC_Project") }
            LinkButton("EDRDG licence") { uri.openUri("https://www.edrdg.org/edrdg/licence.html") }
        }
        Spacer(Modifier.height(16.dp))
        Panel {
            Text(stringResource(R.string.jmdict_notice))
            LinkButton("JMdict Project") { uri.openUri("https://www.edrdg.org/wiki/index.php/JMdict-EDICT_Dictionary_Project") }
            LinkButton("EDRDG licence") { uri.openUri("https://www.edrdg.org/edrdg/licence.html") }
        }
        Spacer(Modifier.height(16.dp))
        Panel {
            Text(stringResource(R.string.jlpt_lists))
            LinkButton(stringResource(R.string.waller_link)) { uri.openUri("http://www.tanos.co.uk/jlpt/") }
            LinkButton("kanji-data") { uri.openUri("https://github.com/davidluzgouveia/kanji-data") }
            Text(
                stringResource(R.string.jlpt_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(16.dp))
        Panel {
            Text(stringResource(R.string.fonts_line))
            LinkButton("Noto CJK fonts") { uri.openUri("https://github.com/notofonts/noto-cjk") }
        }
    }
}

@Composable
private fun LinkButton(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick) { Text(label, fontWeight = FontWeight.Bold) }
}
