package com.example.overlay

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.Typeface
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.LinearInterpolator
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.core.model.ColorStyleMode
import com.example.core.model.FloatingButtonConfig
import com.example.core.model.FloatingIconType
import com.example.core.model.FloatingShape
import com.example.core.sound.SfxPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

class OverlayControlService : Service() {

    private var windowManager: WindowManager? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val attachedViews = mutableMapOf<String, Pair<FloatingOrbView, WindowManager.LayoutParams>>()

    companion object {
        const val ACTION_START = "com.example.overlay.START"
        const val ACTION_STOP = "com.example.overlay.STOP"
        private const val CHANNEL_ID = "tyson_xit_overlay_channel"
        private const val NOTIFICATION_ID = 7101

        fun start(context: Context) {
            val intent = Intent(context, OverlayControlService::class.java).apply {
                action = ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, OverlayControlService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching { context.startService(intent) }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as? WindowManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelfClean()
            return START_NOT_STICKY
        }

        startForegroundSafe()

        if (!Settings.canDrawOverlays(this)) {
            stopSelfClean()
            return START_NOT_STICKY
        }

        OverlayStateBus.setServiceRunning(true)
        observeOverlayState()
        return START_STICKY
    }

    private var observerStarted = false

    private fun observeOverlayState() {
        if (observerStarted) return
        observerStarted = true
        serviceScope.launch {
            combine(
                OverlayStateBus.buttons,
                OverlayStateBus.animationsEnabled
            ) { buttons, anims -> buttons to anims }
                .collect { (buttons, anims) ->
                    syncFloatingViews(buttons, anims)
                }
        }
    }

    private fun startForegroundSafe() {
        val notification = buildNotification()
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.overlay_notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.overlay_notification_channel_desc)
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, OverlayControlService::class.java).apply {
                action = ACTION_STOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle(getString(R.string.overlay_notification_title))
            .setContentText(getString(R.string.overlay_notification_text))
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                getString(R.string.overlay_notification_stop),
                stopIntent
            )
            .build()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun syncFloatingViews(buttons: List<FloatingButtonConfig>, animationsEnabled: Boolean) {
        val wm = windowManager ?: return
        if (!Settings.canDrawOverlays(this)) {
            stopSelfClean()
            return
        }

        val visibleButtons = buttons.filter { it.visible }
        val visibleIds = visibleButtons.map { it.id }.toSet()

        // Remove views no longer visible
        val toRemove = attachedViews.keys.filter { it !in visibleIds }
        toRemove.forEach { id ->
            attachedViews.remove(id)?.let { (view, _) ->
                view.stopAnim()
                runCatching { wm.removeView(view) }
            }
        }

        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        for (cfg in visibleButtons) {
            val sizePx = dpToPx(cfg.sizeDp)
            val totalHeightPx = sizePx + dpToPx(18f)
            val existing = attachedViews[cfg.id]

            if (existing == null) {
                val lp = WindowManager.LayoutParams(
                    sizePx + dpToPx(8f),
                    totalHeightPx,
                    overlayType,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    gravity = Gravity.TOP or Gravity.START
                    x = cfg.posX
                    y = cfg.posY
                }

                val view = FloatingOrbView(this, cfg, animationsEnabled)
                attachTouchController(view, lp, cfg.id)
                val added = runCatching {
                    wm.addView(view, lp)
                    true
                }.getOrDefault(false)

                if (added) {
                    attachedViews[cfg.id] = view to lp
                }
            } else {
                val (view, lp) = existing
                view.updateConfig(cfg, animationsEnabled)
                lp.width = sizePx + dpToPx(8f)
                lp.height = totalHeightPx
                if (!view.isDragging) {
                    lp.x = cfg.posX
                    lp.y = cfg.posY
                }
                runCatching { wm.updateViewLayout(view, lp) }
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun attachTouchController(
        view: FloatingOrbView,
        lp: WindowManager.LayoutParams,
        buttonId: String
    ) {
        val wm = windowManager ?: return
        var initialX = 0
        var initialY = 0
        var touchStartX = 0f
        var touchStartY = 0f
        var moved = false

        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    view.isDragging = true
                    moved = false
                    initialX = lp.x
                    initialY = lp.y
                    touchStartX = event.rawX
                    touchStartY = event.rawY
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchStartX).toInt()
                    val dy = (event.rawY - touchStartY).toInt()
                    if (abs(dx) > 8 || abs(dy) > 8) moved = true
                    lp.x = (initialX + dx).coerceAtLeast(0)
                    lp.y = (initialY + dy).coerceAtLeast(40)
                    runCatching { wm.updateViewLayout(view, lp) }
                    true
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    view.isDragging = false
                    if (moved) {
                        OverlayStateBus.emitPosition(buttonId, lp.x, lp.y)
                    } else if (event.action == MotionEvent.ACTION_UP) {
                        val nextActive = !view.currentConfig.isActive
                        if (OverlayStateBus.soundsEnabled.value) {
                            SfxPlayer.play(
                                if (nextActive) OverlayStateBus.sfxOn.value
                                else OverlayStateBus.sfxOff.value
                            )
                        }
                        OverlayStateBus.emitToggle(buttonId, nextActive)
                    }
                    true
                }

                else -> false
            }
        }
    }

    private fun stopSelfClean() {
        val wm = windowManager
        attachedViews.values.forEach { (view, _) ->
            view.stopAnim()
            if (wm != null) runCatching { wm.removeView(view) }
        }
        attachedViews.clear()
        OverlayStateBus.setServiceRunning(false)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        val wm = windowManager
        attachedViews.values.forEach { (view, _) ->
            view.stopAnim()
            if (wm != null) runCatching { wm.removeView(view) }
        }
        attachedViews.clear()
        OverlayStateBus.setServiceRunning(false)
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun dpToPx(dp: Float): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            resources.displayMetrics
        ).toInt()
}

private class FloatingOrbView(
    context: Context,
    var currentConfig: FloatingButtonConfig,
    private var animationsEnabled: Boolean
) : View(context) {

    var isDragging: Boolean = false
    private var rotationAngle = 0f
    private var animator: ValueAnimator? = null

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val path = Path()
    private val rect = RectF()

    init {
        syncAnimator()
    }

    fun updateConfig(cfg: FloatingButtonConfig, anims: Boolean) {
        currentConfig = cfg
        animationsEnabled = anims
        alpha = cfg.opacity.coerceIn(0.25f, 1f)
        syncAnimator()
        invalidate()
    }

    private fun syncAnimator() {
        val shouldAnimate = animationsEnabled && currentConfig.colorMode == ColorStyleMode.ANIMATED_RGB
        if (shouldAnimate && animator == null) {
            animator = ValueAnimator.ofFloat(0f, 360f).apply {
                duration = 2800L
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                addUpdateListener {
                    rotationAngle = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        } else if (!shouldAnimate && animator != null) {
            animator?.cancel()
            animator = null
            invalidate()
        }
    }

    fun stopAnim() {
        animator?.cancel()
        animator = null
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val density = resources.displayMetrics.density
        val orbSize = (width - 8f * density).coerceAtLeast(24f * density)
        val cx = width / 2f
        val cy = orbSize / 2f + 2f * density
        val radius = orbSize / 2f - 3f * density

        val baseColor = Color.rgb(
            (currentConfig.colorRgb shr 16) and 0xFF,
            (currentConfig.colorRgb shr 8) and 0xFF,
            currentConfig.colorRgb and 0xFF
        )

        // Build shape path
        path.reset()
        when (currentConfig.shape) {
            FloatingShape.CIRCLE -> path.addCircle(cx, cy, radius, Path.Direction.CW)
            FloatingShape.SQUARE -> {
                rect.set(cx - radius, cy - radius, cx + radius, cy + radius)
                path.addRoundRect(rect, radius * 0.34f, radius * 0.34f, Path.Direction.CW)
            }
            FloatingShape.CUSTOM -> {
                for (i in 0 until 6) {
                    val angle = Math.toRadians((i * 60 - 30).toDouble())
                    val px = cx + (radius * cos(angle)).toFloat()
                    val py = cy + (radius * sin(angle)).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
            }
        }

        // Translucent dark obsidian core
        fillPaint.shader = LinearGradient(
            cx - radius, cy - radius, cx + radius, cy + radius,
            if (currentConfig.isActive) Color.argb(235, 16, 46, 56) else Color.argb(225, 12, 16, 36),
            if (currentConfig.isActive) Color.argb(235, 42, 20, 74) else Color.argb(225, 22, 12, 42),
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(path, fillPaint)

        // Glowing border
        borderPaint.strokeWidth = (if (currentConfig.isActive) 3.4f else 2.2f) * density
        if (currentConfig.colorMode == ColorStyleMode.ANIMATED_RGB) {
            val matrix = android.graphics.Matrix()
            matrix.setRotate(rotationAngle, cx, cy)
            val sweep = SweepGradient(
                cx, cy,
                intArrayOf(
                    Color.rgb(0, 229, 255),
                    Color.rgb(30, 230, 181),
                    Color.rgb(156, 107, 255),
                    Color.rgb(255, 92, 184),
                    Color.rgb(0, 229, 255)
                ),
                null
            )
            sweep.setLocalMatrix(matrix)
            borderPaint.shader = sweep
        } else {
            borderPaint.shader = LinearGradient(
                cx - radius, cy - radius, cx + radius, cy + radius,
                baseColor,
                Color.rgb(156, 107, 255),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(path, borderPaint)

        // Minimalist geometric icon
        iconPaint.strokeWidth = 2.2f * density
        iconPaint.color = if (currentConfig.isActive) Color.rgb(30, 230, 181) else Color.WHITE
        drawSymbol(canvas, cx, cy, radius * 0.48f, currentConfig.icon)

        // Tiny pill label beneath orb
        val shortLabel = currentConfig.label.take(8).uppercase()
        labelPaint.textSize = 8.5f * density
        val textWidth = labelPaint.measureText(shortLabel)
        val badgeW = (textWidth + 10f * density).coerceAtLeast(36f * density)
        val badgeTop = cy + radius + 3f * density
        val badgeRect = RectF(cx - badgeW / 2f, badgeTop, cx + badgeW / 2f, badgeTop + 13f * density)
        badgeBgPaint.color = if (currentConfig.isActive) Color.argb(225, 16, 120, 108) else Color.argb(215, 10, 14, 30)
        canvas.drawRoundRect(badgeRect, 7f * density, 7f * density, badgeBgPaint)
        canvas.drawText(shortLabel, cx, badgeTop + 9.5f * density, labelPaint)
    }

    private fun drawSymbol(canvas: Canvas, cx: Float, cy: Float, r: Float, type: FloatingIconType) {
        when (type) {
            FloatingIconType.FREEZE -> {
                canvas.drawLine(cx - r, cy, cx + r, cy, iconPaint)
                canvas.drawLine(cx, cy - r, cx, cy + r, iconPaint)
                val d = r * 0.7f
                canvas.drawLine(cx - d, cy - d, cx + d, cy + d, iconPaint)
                canvas.drawLine(cx - d, cy + d, cx + d, cy - d, iconPaint)
            }
            FloatingIconType.GHOST -> {
                val p = Path().apply {
                    moveTo(cx - r * 0.75f, cy + r * 0.8f)
                    lineTo(cx - r * 0.75f, cy - r * 0.1f)
                    arcTo(cx - r * 0.75f, cy - r * 0.85f, cx + r * 0.75f, cy + r * 0.65f, 180f, 180f, false)
                    lineTo(cx + r * 0.75f, cy + r * 0.8f)
                    lineTo(cx + r * 0.25f, cy + r * 0.5f)
                    lineTo(cx, cy + r * 0.8f)
                    lineTo(cx - r * 0.25f, cy + r * 0.5f)
                    close()
                }
                canvas.drawPath(p, iconPaint)
                canvas.drawCircle(cx - r * 0.28f, cy - r * 0.1f, r * 0.12f, iconPaint)
                canvas.drawCircle(cx + r * 0.28f, cy - r * 0.1f, r * 0.12f, iconPaint)
            }
            FloatingIconType.TELEPORT -> {
                canvas.drawCircle(cx, cy, r * 0.82f, iconPaint)
                canvas.drawCircle(cx, cy, r * 0.34f, iconPaint)
            }
            FloatingIconType.BOLT -> {
                val p = Path().apply {
                    moveTo(cx + r * 0.15f, cy - r)
                    lineTo(cx - r * 0.55f, cy + r * 0.1f)
                    lineTo(cx + r * 0.05f, cy + r * 0.1f)
                    lineTo(cx - r * 0.2f, cy + r)
                    lineTo(cx + r * 0.55f, cy - r * 0.1f)
                    lineTo(cx - r * 0.05f, cy - r * 0.1f)
                    close()
                }
                canvas.drawPath(p, iconPaint)
            }
            FloatingIconType.SHIELD -> {
                val p = Path().apply {
                    moveTo(cx, cy - r * 0.9f)
                    lineTo(cx + r * 0.78f, cy - r * 0.5f)
                    lineTo(cx + r * 0.6f, cy + r * 0.35f)
                    lineTo(cx, cy + r * 0.95f)
                    lineTo(cx - r * 0.6f, cy + r * 0.35f)
                    lineTo(cx - r * 0.78f, cy - r * 0.5f)
                    close()
                }
                canvas.drawPath(p, iconPaint)
            }
            FloatingIconType.TARGET -> {
                canvas.drawCircle(cx, cy, r * 0.7f, iconPaint)
                canvas.drawLine(cx - r, cy, cx + r, cy, iconPaint)
                canvas.drawLine(cx, cy - r, cx, cy + r, iconPaint)
            }
            FloatingIconType.TIMER -> {
                canvas.drawCircle(cx, cy + r * 0.1f, r * 0.72f, iconPaint)
                canvas.drawLine(cx, cy + r * 0.1f, cx, cy - r * 0.35f, iconPaint)
                canvas.drawLine(cx, cy + r * 0.1f, cx + r * 0.35f, cy + r * 0.25f, iconPaint)
            }
            FloatingIconType.EYE -> {
                val p = Path().apply {
                    moveTo(cx - r * 0.9f, cy)
                    quadTo(cx, cy - r * 0.95f, cx + r * 0.9f, cy)
                    quadTo(cx, cy + r * 0.95f, cx - r * 0.9f, cy)
                }
                canvas.drawPath(p, iconPaint)
                canvas.drawCircle(cx, cy, r * 0.28f, iconPaint)
            }
        }
    }
}
