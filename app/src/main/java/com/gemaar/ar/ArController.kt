package com.gemaar.ar

import android.os.SystemClock
import android.util.Log
import android.view.MotionEvent
import android.view.ViewConfiguration
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.gemaar.data.Instrument
import com.google.ar.core.AugmentedImage
import com.google.ar.core.AugmentedImageDatabase
import com.google.ar.core.CameraConfig
import com.google.ar.core.CameraConfigFilter
import com.google.ar.core.Config
import com.google.ar.core.Pose
import com.google.ar.core.Session
import com.gemaar.data.ModelScale
import io.github.sceneview.ModelLoadState
import io.github.sceneview.SceneScope
import io.github.sceneview.ar.ARCoreAvailabilityState
import io.github.sceneview.ar.ARCameraPermissionState
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.arcore.position
import io.github.sceneview.ar.arcore.quaternion
import io.github.sceneview.math.Position
import io.github.sceneview.math.Scale
import io.github.sceneview.node.Node as SceneNode
import io.github.sceneview.node.ModelNode as ModelNodeImpl
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelLoadState
import io.github.sceneview.rememberModelLoader
import java.util.EnumSet
import kotlinx.coroutines.delay

/**
 * Berapa lama model ditahan di pose terakhir saat ARCore melaporkan `PAUSED`
 * sebelum model dihapus. ARCore bisa `PAUSED` < 1 detik saat marker sesaat
 * blur/tertutup; tanpa grace ini model terlihat berkedip.
 */
private const val MARKER_LOST_GRACE_MS = 1_000L

/** Pose dan node world-space yang dipakai untuk menahan model saat `PAUSED`. */
private class MarkerNodeState {
    var pose: Pose? = null
    var node: SceneNode? = null
}

/**
 * Pembungkus sesi AR. Semua akses SceneView/ARCore ada di paket `ar/`;
 * `ui/` hanya menerima [ArUiState] dan slot overlay.
 *
 * @param retryToken ubah nilainya untuk memuat ulang model setelah gagal.
 * @param paused `true` saat overlay menutupi AR (panel Pengaturan): sesi AR
 *   dijeda lewat lifecycle, bukan `session.pause()` (F-07 T005).
 */
@Composable
fun ArController(
    instrument: Instrument,
    modifier: Modifier = Modifier,
    modelScale: Float = ModelScale.DEFAULT_TARGET_METERS,
    retryToken: Int = 0,
    paused: Boolean = false,
    notePlayEvent: NotePlayEvent = NotePlayEvent(),
    onUiState: (ArUiState) -> Unit,
    onModelTap: (markerLocalX: Float, markerLocalZ: Float) -> Unit = { _, _ -> },
    onCameraPermissionChanged: (Boolean) -> Unit = {},
    onArCoreAvailabilityChanged: (Boolean) -> Unit = {},
    cameraPermissionOverlay: (@Composable BoxScope.(ARCameraPermissionState) -> Unit)? = null,
    arCoreAvailabilityOverlay: (@Composable BoxScope.(ARCoreAvailabilityState) -> Unit)? = null,
) {
    val context = LocalContext.current
    val touchSlop = remember(context) {
        ViewConfiguration.get(context).scaledTouchSlop.toFloat()
    }
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val markerBitmap = remember(context) { MarkerRepository.loadBitmap(context) }
    val markerState = remember { MarkerNodeState() }

    // F-07 T005 — pause AR saat panel Pengaturan terbuka.
    // SceneView memasang observer pada lifecycle yang kita berikan
    // (`ARSceneView(lifecycle = ...)`): ON_RESUME → `ARCore.resume()`,
    // ON_PAUSE → `ARCore.pause()`. Karena itu kita beri lifecycle sendiri yang
    // ditahan di STARTED selama overlay terbuka, lalu dikembalikan ke RESUMED.
    // Jangan memanggil `session.pause()` mentah (tasks.md Rules): frame loop,
    // pelepasan kamera, dan pengaman resume tetap milik SceneView.
    val hostLifecycle = LocalLifecycleOwner.current.lifecycle
    val arOwner = remember {
        object : LifecycleOwner {
            val registry = LifecycleRegistry(this)
            override val lifecycle: Lifecycle get() = registry
        }
    }
    val pausedNow by rememberUpdatedState(paused)
    // Sesi AR hanya RESUMED kalau host juga RESUMED dan overlay tertutup;
    // selain itu AR dijeda (INITIALIZED → STARTED, tanpa DESTROYED, supaya
    // sesi ARCore tidak dibuang dan marker tidak perlu dipindai ulang).
    val syncArLifecycle = {
        arOwner.registry.currentState =
            if (pausedNow || !hostLifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                Lifecycle.State.STARTED
            } else {
                Lifecycle.State.RESUMED
            }
    }

    // Ikuti siklus host (app ke background tetap menjeda AR).
    DisposableEffect(hostLifecycle, arOwner) {
        val observer = LifecycleEventObserver { _, _ -> syncArLifecycle() }
        hostLifecycle.addObserver(observer)
        onDispose { hostLifecycle.removeObserver(observer) }
    }

    LaunchedEffect(paused) { syncArLifecycle() }

    var trackedImage by remember { mutableStateOf<AugmentedImage?>(null) }
    var hasEverTracked by remember { mutableStateOf(false) }
    var markerInView by remember { mutableStateOf(false) }
    var lostSince by remember { mutableStateOf<Long?>(null) }

    Log.d("GemaArScale", "instrument=${instrument.id} scale=$modelScale")
    val modelState = key(instrument.id, modelScale, retryToken) {
        rememberModelLoadState(modelLoader, instrument.modelAsset)
    }
    // F-10: tiga GLB simbol dimuat sekali; instance dipakai ulang tiap nada.
    val noteSymbolModels = listOf(
        rememberModelLoadState(modelLoader, "models/note_eighth.glb"),
        rememberModelLoadState(modelLoader, "models/note_beamed.glb"),
        rememberModelLoadState(modelLoader, "models/note_beamed_four.glb"),
    )
    var activeNoteSymbols by remember { mutableStateOf<List<ActiveNoteSymbol>>(emptyList()) }
    var noteSymbolSequence by remember { mutableStateOf(0) }
    // Tinggi atas model yang sebenarnya (meter, ruang marker). Diambil dari
    // bounding box node model saat runtime karena `centerOrigin` SceneView bisa
    // menggeser model dari asumsi rasio tinggi statis.
    var modelTopY by remember { mutableStateOf<Float?>(null) }

    LaunchedEffect(instrument.id) {
        activeNoteSymbols = emptyList()
        modelTopY = null
    }
    LaunchedEffect(trackedImage) {
        if (trackedImage == null) activeNoteSymbols = emptyList()
    }
    LaunchedEffect(notePlayEvent.token) {
        if (notePlayEvent.token == 0) return@LaunchedEffect
        val target = NoteSymbolPlacement.targetFor(
            instrumentId = instrument.id,
            noteIndex = notePlayEvent.noteIndex,
            modelScale = modelScale,
            modelTopY = modelTopY,
        ) ?: return@LaunchedEffect
        activeNoteSymbols = NoteSymbolQueue.push(
            current = activeNoteSymbols,
            id = notePlayEvent.token,
            target = target,
            sequence = noteSymbolSequence,
            modelCount = noteSymbolModels.size,
        )
        noteSymbolSequence += 1
    }

    val hasMarker = trackedImage != null
    LaunchedEffect(hasMarker) {
        if (hasMarker) hasEverTracked = true
    }

    // Beri waktu singkat sebelum menyembunyikan model. ARCore bisa sesaat
    // melaporkan LAST_KNOWN_POSE saat marker masih terlihat; tanpa grace period
    // model akan berkedip.
    LaunchedEffect(lostSince) {
        val started = lostSince ?: return@LaunchedEffect
        delay(MARKER_LOST_GRACE_MS)
        if (lostSince == started) {
            Log.d("GemaArMarker", "visible=false (grace expired)")
            trackedImage = null
            lostSince = null
        }
    }

    val state: ArUiState = when {
        markerBitmap == null ->
            ArUiState.ModelError("Marker AR tidak bisa dimuat.")
        modelState is ModelLoadState.Failed ->
            ArUiState.ModelError(
                modelState.error.message ?: "Model ${instrument.name} gagal dimuat.",
            )
        modelState is ModelLoadState.Loading ->
            ArUiState.ModelLoading(modelState.progress.fraction)
        hasMarker && markerInView -> ArUiState.Placed
        hasMarker -> ArUiState.MarkerOutOfView
        hasEverTracked -> ArUiState.MarkerLost
        else -> ArUiState.Scanning
    }

    val notifyState by rememberUpdatedState(onUiState)
    val notifyTap by rememberUpdatedState(onModelTap)
    LaunchedEffect(state) { notifyState(state) }

    var downX by remember { mutableFloatStateOf(0f) }
    var downY by remember { mutableFloatStateOf(0f) }
    var isTap by remember { mutableStateOf(false) }

    ARSceneView(
        modifier = modifier,
        engine = engine,
        modelLoader = modelLoader,
        planeFindingMode = Config.PlaneFindingMode.DISABLED,
        sessionCameraConfig = ::balancedCameraConfig,
        // F-07 T005: lifecycle yang bisa dijeda; SceneView yang mengurus
        // ARCore pause/resume, jadi sesi tetap sama setelah panel ditutup.
        lifecycle = arOwner.lifecycle,
        onSessionCreated = { session ->
            val camera = session.cameraConfig
            Log.d(
                "GemaArCamera",
                "camera=${camera.cameraId} size=${camera.imageSize} " +
                    "fps=${camera.fpsRange} facing=${camera.facingDirection}",
            )
        },
        sessionConfiguration = { session, config ->
            config.augmentedImageDatabase = AugmentedImageDatabase(session).also { database ->
                markerBitmap?.let { bitmap ->
                    database.addImage(
                        MarkerRepository.IMAGE_NAME,
                        bitmap,
                        MarkerRepository.PHYSICAL_WIDTH_METERS,
                    )
                }
            }
            config.focusMode = Config.FocusMode.AUTO
        },
        onTouchEvent = { event, hitResult ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.x
                    downY = event.y
                    isTap = true
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    if (isTap) {
                        val dx = event.x - downX
                        val dy = event.y - downY
                        if (dx * dx + dy * dy > touchSlop * touchSlop) {
                            isTap = false
                        }
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (isTap && hitResult != null) {
                        markerState.pose?.let { markerPose ->
                            val world = hitResult.getWorldPosition()
                            val local = markerPose.inverse().transformPoint(
                                floatArrayOf(world.x, world.y, world.z),
                            )
                            notifyTap(local[0], local[2])
                        }
                    }
                    isTap = false
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    isTap = false
                    true
                }
                else -> false
            }
        },
        onSessionUpdated = { session, _ ->
            val image = session
                .getAllTrackables(AugmentedImage::class.java)
                .firstOrNull { it.name == MarkerRepository.IMAGE_NAME }
            val visible = image != null && isMarkerVisible(image.trackingState)
            markerInView =
                image?.trackingMethod == AugmentedImage.TrackingMethod.FULL_TRACKING

            // Pose hanya diperbarui saat FULL_TRACKING. Saat PAUSED/
            // LAST_KNOWN_POSE pose estimasi bisa melenceng; bekukan pose
            // terakhir supaya model tidak tertarik ke kamera/membesar.
            if (image != null &&
                image.trackingMethod == AugmentedImage.TrackingMethod.FULL_TRACKING
            ) {
                val pose = image.centerPose
                markerState.pose = pose
                markerState.node?.takeUnless { it.isDestroyed }?.let { node ->
                    node.worldPosition = pose.position
                    node.worldQuaternion = pose.quaternion
                }
            }

            // Hanya tulis state saat status berubah, bukan tiap frame.
            if (visible) {
                lostSince = null
                if (trackedImage == null) {
                    Log.d("GemaArMarker", "visible=true")
                    trackedImage = image
                }
            } else if (trackedImage != null && lostSince == null) {
                Log.d(
                    "GemaArMarker",
                    "lost grace state=${image?.trackingState} method=${image?.trackingMethod}",
                )
                lostSince = SystemClock.elapsedRealtime()
            }
        },
        onCameraPermissionStateChanged = { permissionState ->
            onCameraPermissionChanged(permissionState != null)
        },
        onARCoreAvailability = { availability ->
            onArCoreAvailabilityChanged(availability != null)
        },
        cameraPermissionOverlay = cameraPermissionOverlay,
        arCoreAvailabilityOverlay = arCoreAvailabilityOverlay,
    ) {
        // Node world-space, bukan AugmentedImageNode: node trackable SceneView
        // menyembunyikan diri seketika saat TrackingState berubah ke PAUSED.
        // Node ini tetap di pose terakhir sampai grace berakhir.
        trackedImage?.let {
            Node(
                apply = {
                    markerState.node = this
                    markerState.pose?.let { pose ->
                        worldPosition = pose.position
                        worldQuaternion = pose.quaternion
                    }
                },
            ) {
                (modelState as? ModelLoadState.Ready)?.let { ready ->
                    ModelNode(
                        modelInstance = ready.instance,
                        scaleToUnits = modelScale,
                        centerOrigin = Position(0f, -1f, 0f),
                        apply = {
                            // Tinggi atas model yang sebenarnya (ruang marker).
                            // `centerOrigin` bisa menggeser model dari asumsi
                            // rasio tinggi statis, jadi ambil dari bounding box.
                            val box = boundingBox
                            modelTopY = position.y +
                                (box.center[1] + box.halfExtent[1]) * scale.y
                        },
                    )
                }
                // F-10: simbol nada di atas bagian alat yang ditekan.
                activeNoteSymbols.forEach { symbol ->
                    key(symbol.id) {
                        val ready = noteSymbolModels
                            .getOrNull(symbol.modelIndex) as? ModelLoadState.Ready
                        if (ready != null) {
                            NoteSymbolNode(
                                ready = ready,
                                target = symbol.target,
                                modelScale = modelScale,
                                onFinished = {
                                    activeNoteSymbols = NoteSymbolQueue.remove(
                                        activeNoteSymbols,
                                        symbol.id,
                                    )
                                },
                            )
                        } else {
                            // Model simbol belum/gagal dimuat: jangan biarkan
                            // entri tanpa node menumpuk di daftar aktif.
                            LaunchedEffect(symbol.id) {
                                activeNoteSymbols = NoteSymbolQueue.remove(
                                    activeNoteSymbols,
                                    symbol.id,
                                )
                            }
                        }
                    }
                }
                DisposableEffect(Unit) {
                    onDispose { markerState.node = null }
                }
            }
        }
    }
}


/** Simbol nada yang muncul di atas bagian alat, lalu naik dan memudar. */
@Composable
private fun SceneScope.NoteSymbolNode(
    ready: ModelLoadState.Ready,
    target: NoteSymbolTarget,
    modelScale: Float,
    onFinished: () -> Unit,
) {
    // F-10 T006: animasi mengubah transform node langsung, tanpa state Compose,
    // supaya tidak ada recomposition per frame selama simbol tampil.
    val nodeRef = remember { NoteSymbolNodeRef() }
    val currentOnFinished by rememberUpdatedState(onFinished)
    val baseSize = NoteSymbolPlacement.symbolSize(modelScale)
    val riseDistance = NoteSymbolPlacement.riseDistance(modelScale)
    LaunchedEffect(Unit) {
        val start = SystemClock.elapsedRealtime()
        while (true) {
            val elapsed = SystemClock.elapsedRealtime() - start
            if (elapsed >= NoteSymbolPlacement.LIFETIME_MS) {
                currentOnFinished()
                break
            }
            val t = (elapsed / NoteSymbolPlacement.LIFETIME_MS.toFloat())
                .coerceIn(0f, 1f)
            val pop = if (t < 0.2f) 0.45f + 2.75f * t else 1f
            // Fade perlahan: mulai di pertengahan umur simbol (±750 ms).
            val fade = if (t > 0.5f) ((1f - t) / 0.5f).coerceIn(0f, 1f) else 1f
            nodeRef.node?.let { node ->
                node.scale = Scale(baseSize * pop * fade)
                node.position = Position(target.x, target.y + riseDistance * t, target.z)
            }
            delay(16)
        }
    }
    ModelNode(
        modelInstance = ready.instance,
        scale = Scale(baseSize),
        position = Position(target.x, target.y, target.z),
        apply = { nodeRef.node = this },
    )
}

/** Pegangan node simbol agar animasi tidak memicu recomposition. */
private class NoteSymbolNodeRef {
    var node: ModelNodeImpl? = null
}

/**
 * Pilih kamera belakang 30 FPS dengan resolusi maksimal 1080p.
 *
 * Default SceneView memilih resolusi tertinggi (di A25: 4080x3060). Stream
 * sebesar itu membuat GPU/CPU A25 kewalahan dan model berkedip. 1080p tetap
 * cukup untuk marker 21 cm.
 */
private fun balancedCameraConfig(session: Session): CameraConfig {
    return runCatching {
        val filter = CameraConfigFilter(session).apply {
            facingDirection = CameraConfig.FacingDirection.BACK
            targetFps = EnumSet.of(CameraConfig.TargetFps.TARGET_FPS_30)
            depthSensorUsage = EnumSet.of(CameraConfig.DepthSensorUsage.DO_NOT_USE)
            stereoCameraUsage = EnumSet.of(CameraConfig.StereoCameraUsage.DO_NOT_USE)
        }
        val configs = session.getSupportedCameraConfigs(filter)
            .filter { it.facingDirection == CameraConfig.FacingDirection.BACK }
        val fitting = configs.filter {
            it.imageSize.width <= 1920 && it.imageSize.height <= 1080
        }
        fitting.maxByOrNull { it.imageSize.width * it.imageSize.height }
            ?: configs.minByOrNull { it.imageSize.width * it.imageSize.height }
            ?: session.cameraConfig
    }.getOrElse { session.cameraConfig }
}
