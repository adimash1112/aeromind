package kz.aeromind.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kz.aeromind.R
import kz.aeromind.domain.AqiCategory
import kz.aeromind.domain.Advice
import kz.aeromind.domain.GeoPoint
import kz.aeromind.domain.MapStation
import kz.aeromind.domain.clock
import kz.aeromind.domain.distance
import kz.aeromind.domain.number
import kz.aeromind.domain.pm25ToAqi
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import kotlin.math.roundToInt

// Светлая подложка OpenFreeMap: цветные точки датчиков на ней читаются лучше всего.
private const val STYLE_URL = "https://tiles.openfreemap.org/styles/positron"

// Карта светлая, поэтому панели поверх неё тоже светлые. Остальное приложение остаётся тёмным.
private val MapPanel = Color(0xF5FFFFFF)
private val MapInk = Color(0xFF14211B)
private val MapMuted = Color(0xFF55665E)
private val MapAccent = Color(0xFF1E7A57)
private val ALMATY_CENTER = GeoPoint(43.245, 76.915)

private fun hex(color: Long) = "#%06X".format(color and 0xFFFFFF)

private fun features(stations: List<MapStation>) = FeatureCollection.fromFeatures(
    stations.map { s ->
        Feature.fromGeometry(Point.fromLngLat(s.lon, s.lat)).apply {
            addStringProperty("id", s.id.toString())
            addStringProperty("color", hex(AqiCategory.of(pm25ToAqi(s.pm25)).color))
            addStringProperty("label", s.pm25.roundToInt().toString())
            // На тёмных кружках (очень много, опасно) цифра белая, на светлых — тёмная.
            addStringProperty("text", if (AqiCategory.of(pm25ToAqi(s.pm25)).level >= AqiCategory.VERY_UNHEALTHY.level) "#FFFFFF" else "#14211B")
        }
    },
)

private fun meFeatures(point: GeoPoint?) = FeatureCollection.fromFeatures(
    listOfNotNull(point?.let { Feature.fromGeometry(Point.fromLngLat(it.lon, it.lat)) }),
)

private fun selectedFeatures(station: MapStation?) = FeatureCollection.fromFeatures(
    listOfNotNull(station?.let { Feature.fromGeometry(Point.fromLngLat(it.lon, it.lat)) }),
)

private fun addLayers(style: Style) {
    style.addSource(GeoJsonSource("me"))
    style.addSource(GeoJsonSource("stations"))
    style.addSource(GeoJsonSource("selected"))
    // Моё место: мягкий зелёный круг и точка в центре.
    style.addLayer(
        CircleLayer("me-halo", "me").withProperties(
            PropertyFactory.circleRadius(26f),
            PropertyFactory.circleColor("#1E7A57"),
            PropertyFactory.circleOpacity(0.18f),
            PropertyFactory.circleStrokeColor("#1E7A57"),
            PropertyFactory.circleStrokeWidth(1.5f),
            PropertyFactory.circleStrokeOpacity(0.6f),
        ),
    )
    style.addLayer(
        CircleLayer("me-dot", "me").withProperties(
            PropertyFactory.circleRadius(6f),
            PropertyFactory.circleColor("#1E7A57"),
            PropertyFactory.circleStrokeColor("#FFFFFF"),
            PropertyFactory.circleStrokeWidth(2.5f),
        ),
    )
    style.addLayer(
        CircleLayer("stations-dots", "stations").withProperties(
            PropertyFactory.circleRadius(13f),
            PropertyFactory.circleColor(Expression.toColor(Expression.get("color"))),
            PropertyFactory.circleStrokeColor("#FFFFFF"),
            PropertyFactory.circleStrokeWidth(2f),
        ),
    )
    style.addLayer(
        CircleLayer("selected-ring", "selected").withProperties(
            PropertyFactory.circleRadius(19f),
            PropertyFactory.circleColor("#00000000"),
            PropertyFactory.circleStrokeColor("#14211B"),
            PropertyFactory.circleStrokeWidth(2.5f),
        ),
    )
    style.addLayer(
        SymbolLayer("stations-labels", "stations").withProperties(
            PropertyFactory.textField(Expression.get("label")),
            PropertyFactory.textFont(arrayOf("Noto Sans Regular")),
            PropertyFactory.textSize(11f),
            PropertyFactory.textColor(Expression.toColor(Expression.get("text"))),
            PropertyFactory.textAllowOverlap(true),
        ),
    )
}

private tailrec fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}

@Composable
fun MapScreen(state: MapUi, me: GeoPoint?, onLoad: (Boolean) -> Unit, onSelect: (MapStation?) -> Unit) {
    val context = LocalContext.current
    var map by remember { mutableStateOf<MapLibreMap?>(null) }
    var style by remember { mutableStateOf<Style?>(null) }
    var tilesFailed by remember { mutableStateOf(false) }
    val stations by rememberUpdatedState(state.stations)
    val select by rememberUpdatedState(onSelect)
    val mapView = remember {
        MapLibre.getInstance(context)
        // TextureView нужен, чтобы карта участвовала в переходах между вкладками.
        MapView(context, MapLibreMapOptions.createFromAttributes(context).textureMode(true)).apply { onCreate(null) }
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }
    LaunchedEffect(Unit) {
        onLoad(false)
        mapView.addOnDidFailLoadingMapListener { tilesFailed = true }
        mapView.getMapAsync { m ->
            map = m
            val start = me ?: ALMATY_CENTER
            m.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(start.lat, start.lon), 11.5))
            m.uiSettings.isRotateGesturesEnabled = false
            m.uiSettings.isTiltGesturesEnabled = false
            m.setStyle(STYLE_URL) { loaded ->
                addLayers(loaded)
                style = loaded
            }
            m.addOnMapClickListener { point ->
                val screen = m.projection.toScreenLocation(point)
                val reach = 28f * context.resources.displayMetrics.density / 2
                val box = android.graphics.RectF(screen.x - reach, screen.y - reach, screen.x + reach, screen.y + reach)
                val id = m.queryRenderedFeatures(box, "stations-dots").firstOrNull()?.getStringProperty("id")?.toLongOrNull()
                select(stations.firstOrNull { it.id == id })
                true
            }
        }
    }
    LaunchedEffect(style, state.stations) { style?.getSourceAs<GeoJsonSource>("stations")?.setGeoJson(features(state.stations)) }
    LaunchedEffect(style, me) { style?.getSourceAs<GeoJsonSource>("me")?.setGeoJson(meFeatures(me)) }
    LaunchedEffect(style, state.selected) { style?.getSourceAs<GeoJsonSource>("selected")?.setGeoJson(selectedFeatures(state.selected)) }
    // Карточка занимает нижнюю половину экрана, поэтому выбранный датчик поднимаем в полосу между легендой и карточкой.
    LaunchedEffect(map, state.selected?.id) {
        val m = map ?: return@LaunchedEffect
        val selected = state.selected ?: return@LaunchedEffect
        val h = mapView.height.toFloat()
        if (h <= 0f) return@LaunchedEffect
        val y = m.projection.toScreenLocation(LatLng(selected.lat, selected.lon)).y
        if (y > h * 0.30f || y < h * 0.21f) m.scrollBy(0f, h * 0.255f - y, 450L)
    }

    // Карта светлая: значки в строке состояния должны быть тёмными, пока открыта эта вкладка.
    val view = LocalView.current
    DisposableEffect(view) {
        val window = view.context.activity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        // Приложение красит строку состояния в графит; на карте она прозрачная, карта идёт под ней.
        @Suppress("DEPRECATION")
        window?.statusBarColor = android.graphics.Color.TRANSPARENT
        controller?.isAppearanceLightStatusBars = true
        onDispose {
            @Suppress("DEPRECATION")
            window?.statusBarColor = Graphite.toArgb()
            controller?.isAppearanceLightStatusBars = false
        }
    }

    Box(Modifier.fillMaxSize()) {
        AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
        // Светлая подложка под строкой состояния: тёмные значки читаются на любой части карты.
        Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(Color(0xE6FFFFFF)).align(Alignment.TopCenter))
        Column(Modifier.statusBarsPadding().padding(12.dp).widthIn(max = 560.dp).align(Alignment.TopCenter)) {
            Legend(state, onLoad)
            if (tilesFailed) {
                Spacer(Modifier.height(8.dp))
                Panel(color = MapPanel) { Caption("Не загрузилась подложка карты. Проверьте интернет и откройте карту ещё раз.", color = MapMuted) }
            }
        }
        FilledTonalIconButton(
            onClick = {
                val target = me ?: ALMATY_CENTER
                map?.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(target.lat, target.lon), 12.5), 700)
            },
            modifier = Modifier.align(Alignment.CenterEnd).padding(12.dp).size(52.dp),
            colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = MapPanel, contentColor = MapAccent),
        ) { Ic(R.drawable.ic_locate, "Показать моё место", MapAccent) }

        // Карточка помнит последний выбор, чтобы плавно уехать вниз при закрытии.
        var shown by remember { mutableStateOf<MapStation?>(null) }
        if (state.selected != null) shown = state.selected
        AnimatedVisibility(
            visible = state.selected != null,
            enter = slideInVertically(spring(dampingRatio = 0.8f, stiffness = 380f)) { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter).padding(start = 12.dp, end = 12.dp, bottom = 40.dp).widthIn(max = 560.dp),
        ) {
            shown?.let { StationCard(it, state, me) { onSelect(null) } }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Legend(state: MapUi, onLoad: (Boolean) -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(MapPanel).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Heading("Где сейчас пыльно", color = MapInk)
                Caption(
                    when {
                        state.loading -> "Загружаем датчики…"
                        state.failed -> "Не получилось загрузить датчики"
                        state.stations.isEmpty() -> "Свежих замеров нет"
                        else -> "PM2.5, мкг/м³ · датчиков: ${state.stations.size} · ${clock(state.loadedAt)}"
                    },
                    color = MapMuted,
                )
            }
            IconButton(onClick = { onLoad(true) }, enabled = !state.loading) { Ic(R.drawable.ic_refresh, "Обновить карту", MapInk) }
        }
        if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 6.dp), color = MapAccent, trackColor = Color(0x1A1E7A57))
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            AqiCategory.entries.forEach { c ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(Color(c.color)))
                    Spacer(Modifier.width(4.dp))
                    Caption(c.amount, color = MapInk)
                }
            }
        }
    }
}

@Composable
private fun StationCard(station: MapStation, state: MapUi, me: GeoPoint?, onClose: () -> Unit) {
    val details = state.details
    val value = details?.pm25 ?: station.pm25
    val category = AqiCategory.of(pm25ToAqi(value))
    val uri = LocalUriHandler.current
    Panel(color = MapPanel) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Heading("Здесь пыли ${category.amount}", Modifier.weight(1f), MapInk)
            Text("✕", color = MapMuted, fontSize = 20.sp, modifier = Modifier.pressable(onClose).padding(8.dp))
        }
        Caption(station.name, color = MapMuted)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(number(value), fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MapInk)
            Spacer(Modifier.width(8.dp))
            Caption("мкг/м³ · PM2.5", color = MapMuted)
            Spacer(Modifier.weight(1f))
            LevelChip(category, textColor = MapInk)
        }
        Spacer(Modifier.height(12.dp))
        MapAdvice(state)
        Spacer(Modifier.height(10.dp))
        when {
            state.detailsLoading -> Caption("Уточняем время замера…", color = MapMuted)
            details == null -> Caption("Не получилось получить подробности. Значение — за последний час.", color = MapMuted)
            else -> {
                val away = if (me != null) " · ${distance(details.distanceM)} от вас" else ""
                Caption(
                    "Замер в ${clock(details.measuredAt)}$away" + if (details.isFresh(System.currentTimeMillis())) "" else " · устарел",
                    color = MapMuted,
                )
                LicenseLines(details, uri, MapMuted, MapAccent)
            }
        }
    }
}

/** Короткий совет ИИ-агента для выбранного датчика. Приходит параллельно с подробностями. */
@Composable
private fun MapAdvice(state: MapUi) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0x141E7A57)).padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Ic(R.drawable.ic_sparkle, null, MapAccent, 18.dp)
            Spacer(Modifier.width(8.dp))
            Text("Совет ИИ-агента", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MapAccent)
        }
        Spacer(Modifier.height(6.dp))
        val advice: Advice? = state.advice
        when {
            state.adviceState == AdviceUi.NoKey -> Caption("Добавьте ключ в настройках, чтобы получать советы ИИ-агента.", color = MapMuted)
            state.adviceState is AdviceUi.Error -> Caption(
                state.adviceState.message.ifBlank { "Совет сейчас недоступен." } + " Замер выше остаётся верным.",
                color = MapMuted,
            )
            advice == null -> {
                Caption("ИИ-агент подбирает совет…", color = MapMuted)
                LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp), color = MapAccent, trackColor = Color(0x1A1E7A57))
            }
            else -> {
                Text(advice.summary, fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold, color = MapInk)
                ActionList(advice.actions.take(2), MapAccent, MapInk)
                Caption("ИИ может ошибаться.", Modifier.padding(top = 8.dp), color = MapMuted)
            }
        }
    }
}
