package kz.aeromind

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kz.aeromind.ui.AeroTheme
import kz.aeromind.ui.AppViewModel
import kz.aeromind.ui.ChatScreen
import kz.aeromind.ui.Graphite
import kz.aeromind.ui.HomeActions
import kz.aeromind.ui.HomeScreen
import kz.aeromind.ui.Ic
import kz.aeromind.ui.MapScreen
import kz.aeromind.ui.Mint
import kz.aeromind.ui.OnboardingScreen
import kz.aeromind.ui.SettingsScreen
import kz.aeromind.ui.Surface
import kz.aeromind.ui.TextMuted
import kz.aeromind.work.Notifier

private const val HOME = 0
private const val MAP = 1
private const val CHAT = 2
private const val SETTINGS = 3

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()

    // Идёт первый запуск: после местоположения спрашиваем уведомления.
    private var onboarding = false
    private var locationGranted = false

    private val locationPermission = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val granted = result.values.any { it } || vm.repo.locator.hasAny()
        if (onboarding) {
            locationGranted = granted
            askNotifications()
        } else {
            vm.onPermissionResult(granted)
        }
    }
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.setAlerts(granted)
        finishOnboarding()
    }
    private val backgroundPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.setBackgroundLocation(granted)
    }

    private fun askLocation() = locationPermission.launch(
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
    )

    private fun askNotifications() {
        if (Build.VERSION.SDK_INT >= 33) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            vm.setAlerts(true)
            finishOnboarding()
        }
    }

    private fun finishOnboarding() {
        if (!onboarding) return
        onboarding = false
        vm.finishOnboarding(locationGranted)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("onboarding", onboarding)
        outState.putBoolean("locationGranted", locationGranted)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onboarding = savedInstanceState?.getBoolean("onboarding") == true
        locationGranted = savedInstanceState?.getBoolean("locationGranted") == true
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Graphite.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Graphite.toArgb()),
        )
        setContent {
            AeroTheme {
                val settings by vm.settings.collectAsStateWithLifecycle()
                AnimatedContent(
                    targetState = settings.onboarded,
                    transitionSpec = { fadeIn(tween(450)) togetherWith fadeOut(tween(250)) },
                    modifier = Modifier.fillMaxSize().background(Graphite),
                    label = "onboarding",
                ) { onboarded ->
                    if (onboarded) {
                        Main()
                    } else {
                        OnboardingScreen(onStart = { onboarding = true; askLocation() })
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    private fun Main() {
        var tab by rememberSaveable { mutableIntStateOf(HOME) }
        val cache by vm.cache.collectAsStateWithLifecycle()
        val settings by vm.settings.collectAsStateWithLifecycle()
        val prompt by vm.prompt.collectAsStateWithLifecycle()
        val loading by vm.loading.collectAsStateWithLifecycle()
        val advice by vm.advice.collectAsStateWithLifecycle()
        val chat by vm.chat.collectAsStateWithLifecycle()
        val chatBusy by vm.chatBusy.collectAsStateWithLifecycle()
        val keyMasked by vm.keyMasked.collectAsStateWithLifecycle()
        val map by vm.map.collectAsStateWithLifecycle()
        BackHandler(enabled = tab != HOME) { tab = HOME }

        Scaffold(
            containerColor = Graphite,
            contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
            bottomBar = {
                // В чате панель скрыта, как на макете: есть кнопка «назад».
                if (tab != CHAT) {
                    ShortNavigationBar(containerColor = Surface) {
                        listOf(
                            Triple(HOME, "Главная", R.drawable.ic_home),
                            Triple(MAP, "Карта", R.drawable.ic_map),
                            Triple(CHAT, "ИИ-агент", R.drawable.ic_chat),
                            Triple(SETTINGS, "Настройки", R.drawable.ic_settings),
                        ).forEach { (index, label, icon) ->
                            ShortNavigationBarItem(
                                selected = tab == index,
                                onClick = { tab = index },
                                icon = { Ic(icon, null, if (tab == index) Mint else TextMuted) },
                                label = { Text(label, color = if (tab == index) Mint else TextMuted) },
                            )
                        }
                    }
                }
            },
        ) { padding ->
            AnimatedContent(
                targetState = tab,
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    (fadeIn(tween(240, delayMillis = 60)) + slideInHorizontally(spring(stiffness = 500f)) { direction * it / 12 }) togetherWith
                        fadeOut(tween(100))
                },
                modifier = Modifier.padding(padding).fillMaxSize(),
                label = "tabs",
            ) { page ->
                when (page) {
                    HOME -> Box(Modifier.statusBarsPadding()) {
                        HomeScreen(
                            cache = cache,
                            prompt = prompt,
                            loading = loading,
                            advice = advice,
                            validAdvice = vm.repo.validAdvice(cache),
                            alertsOn = settings.alertsEnabled && Notifier.canNotify(this@MainActivity),
                            actions = HomeActions(
                                askPermission = ::askLocation,
                                pickDistrict = vm::showDistrictPicker,
                                district = vm::chooseDistrict,
                                dismissPrompt = vm::dismissPrompt,
                                refresh = vm::refresh,
                                retryAdvice = vm::loadAdvice,
                                openChat = { tab = CHAT },
                                openSettings = { tab = SETTINGS },
                            ),
                        )
                    }
                    MAP -> MapScreen(map, cache.place?.point, vm::loadMap, vm::selectStation)
                    CHAT -> ChatScreen(
                        messages = chat,
                        busy = chatBusy,
                        hasKey = keyMasked != null,
                        onSend = vm::send,
                        onNew = vm::newConversation,
                        onBack = { tab = HOME },
                        onOpenSettings = { tab = SETTINGS },
                    )
                    else -> Box(Modifier.statusBarsPadding()) {
                        SettingsScreen(
                            settings = settings,
                            keyMasked = keyMasked,
                            placeLabel = cache.place?.label,
                            notificationsBlocked = !Notifier.canNotify(this@MainActivity),
                            onSaveKey = vm::saveKey,
                            onDeleteKey = vm::deleteKey,
                            onAlerts = { on ->
                                if (on && !Notifier.canNotify(this@MainActivity)) {
                                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    vm.setAlerts(on)
                                }
                            },
                            onBackgroundLocation = { on ->
                                when {
                                    !on -> vm.setBackgroundLocation(false)
                                    !vm.repo.locator.hasAny() -> askLocation()
                                    Build.VERSION.SDK_INT >= 29 && !vm.repo.locator.hasBackground() ->
                                        backgroundPermission.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                                    else -> vm.setBackgroundLocation(true)
                                }
                            },
                            onWidgetAdvice = vm::setWidgetAdvice,
                            onUseLocation = {
                                tab = HOME
                                if (vm.repo.locator.hasAny()) vm.locate() else askLocation()
                            },
                            onPickDistrict = { tab = HOME; vm.showDistrictPicker() },
                        )
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        vm.onOpen()
    }
}
