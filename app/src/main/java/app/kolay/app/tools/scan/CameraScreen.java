package app.kolay.app.tools.scan;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import app.kolay.app.doc.PhotoPick;
import app.kolay.app.ui.*;
import java.util.ArrayList;
import java.util.List;

/**
 * First page of the scanner: live camera with the detected page outline, manual shutter, auto capture (on by default: the
 * outline and the picture hold still for {@link #STEADY_MS}, a ring fills meanwhile; the next page only after the outline was
 * lost or moved), torch, gallery import and a strip of the pages so far. A source of the documents flow: leaving it keeps the pages ({@link DocsScreen} owns them).
 * The camera runs only while this screen is on top and the app is in the foreground.
 */
final class CameraScreen extends Screen implements DocCamera.Listener {
    private static final int REQ_CAMERA = 73, REQ_GALLERY = 74;
    private static final long STEADY_MS = 300, COOLDOWN_MS = 1500;
    /**
     * Steadiness: raw corners within {@link #STEADY_TOL} (normalised) of where the steady stretch began, frame difference
     * below {@link #FRAME_MOTION} (grey levels) and, where there is a gyroscope, rotation below {@link #GYRO_MOTION} rad/s.
     * After a shot the outline must be lost or move by {@link #REARM} before the next one.
     */
    private static final float STEADY_TOL = 0.02f, FRAME_MOTION = 6f, GYRO_MOTION = 0.25f, REARM = 0.12f, OUTLIER = 0.08f;

    private final ScanSession s;
    private DocCamera cam;
    private Header header;
    private FrameLayout cameraCard, torchBtn;
    private LinearLayout statePanel, strip, footer;
    private HorizontalScrollView stripScroll;
    private TextView stateTitle, stateText, stateBtn, hint, autoChip, done;
    private ImageView torchIcon;
    private View dim;
    private Overlay overlay;
    /** The capture screen is locked to portrait, so the phone is always upright: stills are saved upright, never turned. */
    private static final int DEVICE_ROTATION = 0;
    private int origOrient = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
    private boolean locked;
    private boolean shown, asked, away, autoOn, armed = true;
    private long steadySince, movedAt, lastShot;     // steadySince: start of the current still stretch of the corners, 0 = none
    private float[] smooth, shotQuad, pendingHint;   // smooth: the stabiliser's shown outline (its array) or null
    private final QuadStabilizer stab = new QuadStabilizer();
    private final float[] anchor = new float[8], aligned = new float[8];
    private boolean shooting;
    private SensorManager sensors;
    private Sensor gyro;
    private final SensorEventListener gyroListener = new SensorEventListener() {
        @Override public void onSensorChanged(SensorEvent e) {
            float x = e.values[0], y = e.values[1], z = e.values[2];
            if (x * x + y * y + z * z > GYRO_MOTION * GYRO_MOTION) movedAt = SystemClock.uptimeMillis();
        }
        @Override public void onAccuracyChanged(Sensor sn, int a) { }
    };

    CameraScreen(ScanSession s) { this.s = s; }

    @Override public View create() {
        Palette p = c.p;
        autoOn = c.a.getSharedPreferences("scan", 0).getBoolean("auto", true);
        sensors = (SensorManager) c.a.getSystemService(android.content.Context.SENSOR_SERVICE);
        gyro = sensors == null ? null : sensors.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        LinearLayout page = new LinearLayout(c.a);
        page.setOrientation(LinearLayout.VERTICAL);
        header = new Header(c, "Belge Tarayıcı", subtitle(), this::back);
        page.addView(header.view);

        FrameLayout stage = new FrameLayout(c.a);
        stage.setPadding(c.dp(Ui.GUTTER), 0, c.dp(Ui.GUTTER), c.dp(10));
        cameraCard = new FrameLayout(c.a);
        Ui.surface(c, cameraCard, p.surface2, 22, false);
        cameraCard.setClipToOutline(true);
        TextureView tv = new TextureView(c.a);
        tv.setKeepScreenOn(true);   // no auto screen-off while the scanner is on screen
        cameraCard.addView(tv, new FrameLayout.LayoutParams(-1, -1));
        cam = new DocCamera(c.a, tv, this);
        overlay = new Overlay();
        cameraCard.addView(overlay, new FrameLayout.LayoutParams(-1, -1));
        dim = new View(c.a);   // shutter cue: a short dark dim, no flash
        dim.setBackgroundColor(Color.BLACK);
        dim.setAlpha(0f);
        cameraCard.addView(dim, new FrameLayout.LayoutParams(-1, -1));

        autoChip = Ui.text(c, "", 13, Color.WHITE, 600);
        autoChip.setGravity(Gravity.CENTER);
        autoChip.setPadding(c.dp(12), 0, c.dp(12), 0);
        autoChip.setClickable(true);
        autoChip.setOnClickListener(v -> {
            Ui.haptic(v, HapticFeedbackConstants.CLOCK_TICK);
            autoOn = !autoOn; armed = true; steadySince = 0;
            c.a.getSharedPreferences("scan", 0).edit().putBoolean("auto", autoOn).apply();
            paintAuto();
        });
        Ui.press(autoChip);
        FrameLayout.LayoutParams al = new FrameLayout.LayoutParams(-2, c.dp(44), Gravity.TOP | Gravity.START);
        al.setMargins(c.dp(12), c.dp(12), 0, 0);
        cameraCard.addView(autoChip, al);
        paintAuto();

        hint = Ui.text(c, "", 13, Color.WHITE, 500);
        hint.setPadding(c.dp(12), c.dp(7), c.dp(12), c.dp(7));
        hint.setBackground(Ui.rounded(c, p.scrim, 14));
        FrameLayout.LayoutParams hl = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START);
        hl.setMargins(c.dp(12), 0, c.dp(76), c.dp(16));
        cameraCard.addView(hint, hl);

        if (cam.hasTorch()) {
            torchBtn = new FrameLayout(c.a);
            torchIcon = new ImageView(c.a);
            torchBtn.addView(torchIcon, new FrameLayout.LayoutParams(c.dp(24), c.dp(24), Gravity.CENTER));
            torchBtn.setContentDescription("Fener"); torchBtn.setClickable(true);
            paintTorch(false);
            torchBtn.setOnClickListener(v -> {
                Ui.haptic(v, HapticFeedbackConstants.VIRTUAL_KEY);
                cam.setTorch(!cam.torchOn());
                paintTorch(cam.torchOn());
            });
            Ui.press(torchBtn);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(c.dp(52), c.dp(52), Gravity.BOTTOM | Gravity.END);
            lp.setMargins(0, 0, c.dp(12), c.dp(12));
            cameraCard.addView(torchBtn, lp);
        }
        stage.addView(cameraCard, new FrameLayout.LayoutParams(-1, -1));

        statePanel = new LinearLayout(c.a);
        statePanel.setOrientation(LinearLayout.VERTICAL);
        statePanel.setGravity(Gravity.CENTER);
        statePanel.setPadding(c.dp(28), 0, c.dp(28), c.dp(48));
        FrameLayout badge = new FrameLayout(c.a);
        badge.setBackground(Ui.rounded(c, p.primarySoft, 22));
        badge.addView(Ui.icon(c, Icon.Kind.CAMERA, p.onPrimarySoft, 30), new FrameLayout.LayoutParams(c.dp(30), c.dp(30), Gravity.CENTER));
        statePanel.addView(badge, new LinearLayout.LayoutParams(c.dp(68), c.dp(68)));
        stateTitle = Ui.text(c, "", 18, p.ink, 600);
        stateTitle.setGravity(Gravity.CENTER);
        statePanel.addView(stateTitle, Ui.lp(-2, -2, 0, c.dp(18), 0, 0));
        stateText = Ui.text(c, "", 14, p.muted, 400);
        stateText.setGravity(Gravity.CENTER); stateText.setLineSpacing(0, 1.25f);
        statePanel.addView(stateText, Ui.lp(-2, -2, 0, c.dp(8), 0, 0));
        stateBtn = Ui.button(c, "", Ui.Style.PRIMARY, null);
        stateBtn.setMinWidth(c.dp(160));
        statePanel.addView(stateBtn, Ui.lp(-2, c.dp(Ui.H_BTN), 0, c.dp(22), 0, 0));
        TextView galleryAlt = Ui.button(c, "Galeriden seç", Ui.Style.GHOST, Icon.Kind.IMAGE);
        galleryAlt.setOnClickListener(v -> openGallery());
        statePanel.addView(galleryAlt, Ui.lp(-2, c.dp(Ui.H_GHOST), 0, c.dp(8), 0, 0));
        statePanel.setVisibility(View.GONE);
        stage.addView(statePanel, new FrameLayout.LayoutParams(-1, -1));
        page.addView(stage, new LinearLayout.LayoutParams(-1, 0, 1));

        stripScroll = new HorizontalScrollView(c.a);
        stripScroll.setHorizontalScrollBarEnabled(false);
        stripScroll.setClipToPadding(false);
        stripScroll.setPadding(c.dp(Ui.GUTTER), 0, c.dp(Ui.GUTTER), 0);
        strip = new LinearLayout(c.a);
        stripScroll.addView(strip);
        stripScroll.setVisibility(View.GONE);
        page.addView(stripScroll, Ui.lp(-1, c.dp(64), 0, 0, 0, c.dp(10)));

        footer = new LinearLayout(c.a);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setPadding(c.dp(Ui.GUTTER), 0, c.dp(Ui.GUTTER), c.dp(Ui.GUTTER));
        FrameLayout gallery = Ui.iconButton(c, Icon.Kind.IMAGE, "Galeriden ekle", this::openGallery);
        footer.addView(gallery, new LinearLayout.LayoutParams(c.dp(52), c.dp(52)));
        FrameLayout mid = new FrameLayout(c.a);
        Shutter shutter = new Shutter();
        shutter.setContentDescription("Fotoğraf çek");
        shutter.setOnClickListener(v -> shoot(false));
        Ui.press(shutter);
        mid.addView(shutter, new FrameLayout.LayoutParams(c.dp(72), c.dp(72), Gravity.CENTER));
        footer.addView(mid, new LinearLayout.LayoutParams(0, c.dp(76), 1));
        done = Ui.button(c, "Bitti", Ui.Style.PRIMARY, Icon.Kind.CHECK);
        done.setOnClickListener(v -> openPages());
        footer.addView(done, new LinearLayout.LayoutParams(-2, c.dp(52)));
        page.addView(footer, new LinearLayout.LayoutParams(-1, -2));
        refresh();
        return page;
    }

    private String subtitle() {
        int n = s.pages.size();
        return n == 0 ? "Sayfayı çerçeveye al ve çek" : n + " sayfa · devam et ya da Bitti'ye dokun";
    }

    private void paintAuto() {
        autoChip.setText(autoOn ? "Otomatik çekim: açık" : "Otomatik çekim: kapalı");
        autoChip.setBackground(Ui.rounded(c, autoOn ? c.p.primary : c.p.scrim, 18));
        autoChip.setTextColor(autoOn ? c.p.onPrimary : Color.WHITE);
    }

    private void paintTorch(boolean on) {
        if (torchBtn == null) return;
        torchBtn.setBackground(Ui.rounded(c, on ? c.p.primary : c.p.scrim, 26));
        torchIcon.setImageDrawable(new Icon(Icon.Kind.FLASH, on ? c.p.onPrimary : Color.WHITE));
    }

    /** Page strip + counter + Bitti; called whenever the session changes while this screen is on top. */
    private void refresh() {
        if (header == null) return;
        Ui.swapText(header.subtitle, subtitle());
        int n = s.pages.size();
        done.setEnabled(n > 0);
        done.setAlpha(n > 0 ? 1f : 0.45f);
        done.setText(n > 0 ? "Bitti (" + n + ")" : "Bitti");
        strip.removeAllViews();
        for (int i = 0; i < n; i++) {
            ScanSession.Page pg = s.pages.get(i);
            FrameLayout cell = new FrameLayout(c.a);
            cell.setBackground(Ui.rounded(c, c.p.surface2, 10));
            final float r = c.dp(10);
            cell.setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View v, Outline o) { o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), r); }
            });
            cell.setClipToOutline(true);
            if (pg.thumb != null) {
                ImageView iv = new ImageView(c.a);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iv.setImageBitmap(pg.thumb);
                cell.addView(iv, new FrameLayout.LayoutParams(-1, -1));
            } else if (!pg.broken) {
                cell.addView(new Arc(c.a, c.p.primarySoft, c.p.primary, c.dp(2)), new FrameLayout.LayoutParams(c.dp(18), c.dp(18), Gravity.CENTER));
            } else {
                cell.addView(Ui.icon(c, Icon.Kind.IMAGE, c.p.danger, 18), new FrameLayout.LayoutParams(c.dp(18), c.dp(18), Gravity.CENTER));
            }
            TextView num = Ui.text(c, String.valueOf(i + 1), 11, Color.WHITE, 700);
            num.setPadding(c.dp(5), c.dp(1), c.dp(5), c.dp(1));
            num.setBackground(Ui.rounded(c, c.p.scrim, 8));
            FrameLayout.LayoutParams nl = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START);
            nl.setMargins(c.dp(3), 0, 0, c.dp(3));
            cell.addView(num, nl);
            cell.setClickable(true);
            cell.setContentDescription("Sayfa " + (i + 1));
            cell.setOnClickListener(v -> openPages());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(c.dp(46), c.dp(62));
            if (i > 0) lp.setMarginStart(c.dp(8));
            strip.addView(cell, lp);
        }
        stripScroll.setVisibility(n > 0 ? View.VISIBLE : View.GONE);
        if (n > 0) stripScroll.post(() -> stripScroll.fullScroll(View.FOCUS_RIGHT));
    }

    // ---- lifecycle ------------------------------------------------------------------------------------------

    @Override public void onShown() {
        shown = true;
        lockPortrait();
        s.onChange = this::refresh;
        ensureCamera();
    }

    @Override public void onResume() { if (shown && !away) ensureCamera(); }

    @Override public void onPause() { release(); }

    @Override public void onReturn() {
        away = false;
        lockPortrait();
        s.onChange = this::refresh;
        refresh();
        ensureCamera();
    }

    @Override public void onDestroy() { release(); unlockOrientation(); }

    private void lockPortrait() {
        if (locked) return;
        origOrient = c.a.getRequestedOrientation();
        c.a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        locked = true;
    }

    private void unlockOrientation() {
        if (!locked) return;
        locked = false;
        c.a.setRequestedOrientation(origOrient);
    }

    /** Camera, torch, orientation sensor off. */
    private void release() {
        cam.stop();
        paintTorch(false);
        if (gyro != null) sensors.unregisterListener(gyroListener);
        stab.reset(); smooth = null; shooting = false; steadySince = 0;
        overlay.invalidate();
    }

    private boolean granted() { return c.a.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED; }

    private void ensureCamera() {
        if (!shown || away) return;
        if (granted()) {
            statePanel.setVisibility(View.GONE);
            cameraCard.setVisibility(View.VISIBLE);
            if (gyro != null) sensors.registerListener(gyroListener, gyro, SensorManager.SENSOR_DELAY_UI);
            hint.setText("Sayfa aranıyor…");
            cam.start();
        } else if (!asked) {
            asked = true;
            c.a.requestPermissions(new String[]{Manifest.permission.CAMERA}, REQ_CAMERA);
        } else {
            showState("Kamera izni gerekli", "Belgeyi çekmek için kamera izni ver. Galeriden de sayfa ekleyebilirsin.",
                c.a.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) ? "İzin ver" : "Ayarları aç", this::askOrSettings);
        }
    }

    private void askOrSettings() {
        if (c.a.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA))
            c.a.requestPermissions(new String[]{Manifest.permission.CAMERA}, REQ_CAMERA);
        else c.a.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", c.a.getPackageName(), null)));
    }

    @Override public void onPermission(int req, String[] perms, int[] results) { if (req == REQ_CAMERA) ensureCamera(); }

    private void showState(String title, String text, String btn, Runnable action) {
        release();
        cameraCard.setVisibility(View.GONE);
        stateTitle.setText(title); stateText.setText(text); stateBtn.setText(btn);
        stateBtn.setOnClickListener(v -> action.run());
        if (statePanel.getVisibility() != View.VISIBLE) { statePanel.setVisibility(View.VISIBLE); Ui.appear(statePanel, 0); }
    }

    // ---- camera callbacks -----------------------------------------------------------------------------------

    @Override public void onQuad(float[] q, float motion) {
        long now = SystemClock.uptimeMillis();
        if (motion > FRAME_MOTION) movedAt = now;
        float[] m = stab.update(q, now);   // median of recent frames; held briefly through failed frames
        if (m == null) {
            if (smooth != null) {
                smooth = null; steadySince = 0; armed = true;   // the page left the picture: the next one may be shot
                if (!shooting) hint.setText("Sayfa aranıyor…");
            }
            overlay.invalidate();
            return;
        }
        smooth = m;
        if (!armed && shotQuad != null && QuadStabilizer.dist(m, shotQuad) > REARM) armed = true;   // a new page was put down
        if (q != null) {   // the raw corners show the hand's tremor that the median hides; a one-off odd frame is ignored
            QuadStabilizer.align(q, m, aligned);
            if (QuadStabilizer.dist(aligned, m) <= OUTLIER && (steadySince == 0 || QuadStabilizer.dist(aligned, anchor) > STEADY_TOL)) {
                steadySince = now;
                System.arraycopy(aligned, 0, anchor, 0, 8);
            }
        }
        overlay.invalidate();
        if (shooting || q == null) return;   // a held outline neither shoots nor changes the hint
        if (autoOn && armed && steadyFor(now) >= STEADY_MS && now - lastShot > COOLDOWN_MS) { shoot(true); return; }
        hint.setText(autoOn ? (armed ? "Sabit tut…" : "Sonraki sayfayı yerleştir") : "Sayfa bulundu");
    }

    /** How long the outline and the picture have been still (0 when not). */
    private long steadyFor(long now) {
        if (steadySince == 0) return 0;
        return Math.max(0, now - Math.max(steadySince, movedAt));
    }

    private void shoot(boolean auto) {
        if (shooting || cameraCard.getVisibility() != View.VISIBLE) return;
        if (!cam.capture(DEVICE_ROTATION)) { if (!auto) Ui.toast(c, "Kamera hazır değil"); return; }
        shooting = true;
        armed = false;
        lastShot = SystemClock.uptimeMillis();
        // the still is turned by the phone's rotation relative to the (portrait) preview; turn the live outline along
        pendingHint = cam.toStill(smooth, DEVICE_ROTATION);
        shotQuad = smooth == null ? null : smooth.clone();
        hint.setText("Çekiliyor…");
        Ui.haptic(overlay, HapticFeedbackConstants.VIRTUAL_KEY);
        dim.animate().cancel();
        dim.setAlpha(0.3f);
        dim.animate().alpha(0f).setDuration(180).setInterpolator(Ui.EXIT).start();
        cameraCard.animate().cancel();
        cameraCard.setScaleX(0.97f); cameraCard.setScaleY(0.97f);
        cameraCard.animate().scaleX(1f).scaleY(1f).setDuration(180).setInterpolator(Ui.EXIT).start();
    }

    @Override public void onJpeg(byte[] jpeg) {
        shooting = false;
        lastShot = SystemClock.uptimeMillis();
        Ui.haptic(overlay, HapticFeedbackConstants.CONFIRM);
        hint.setText(autoOn ? "Sonraki sayfayı yerleştir" : "Kaydedildi · sonraki sayfa");
        s.addJpeg(jpeg, pendingHint);
        pendingHint = null;
        done.animate().cancel();
        done.setScaleX(1.08f); done.setScaleY(1.08f);
        done.animate().scaleX(1f).scaleY(1f).setDuration(200).setInterpolator(Ui.EXIT).start();
    }

    @Override public void onCaptureFailed() {
        shooting = false;
        hint.setText("Çekilemedi, tekrar dene");
    }

    @Override public void onError(String message) {
        showState("Kamera kullanılamıyor", message, "Tekrar dene", this::ensureCamera);
    }

    // ---- navigation -----------------------------------------------------------------------------------------

    private void leaveForChild() { away = true; release(); }

    private void openPages() {
        if (s.pages.isEmpty()) return;
        leaveForChild();
        unlockOrientation();
        c.nav.push(new PagesScreen(s));
    }

    /** The camera is released before the picker opens and only comes back once the picker has returned. */
    private void openGallery() {
        leaveForChild();
        try { c.a.startActivityForResult(PhotoPick.intent(true), REQ_GALLERY); }
        catch (ActivityNotFoundException e) {
            Ui.toast(c, "Galeri açılamadı");
            away = false;
            ensureCamera();
        }
    }

    @Override public void onActivityResult(int req, int result, Intent data) {
        if (req != REQ_GALLERY) return;
        List<Uri> uris = result == android.app.Activity.RESULT_OK ? PhotoPick.uris(data) : new ArrayList<>();
        if (uris.isEmpty()) { away = false; ensureCamera(); return; }   // cancelled: camera back (start is idempotent)
        s.addUris(uris);
        c.nav.push(new PagesScreen(s));
    }

    private void back() {
        release();
        c.nav.pop();
    }

    @Override public boolean onBack() { back(); return true; }

    // ---- views ----------------------------------------------------------------------------------------------

    /** The detected outline over the preview (letterboxed like the preview itself). */
    private final class Overlay extends View {
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG), fill = new Paint(Paint.ANTI_ALIAS_FLAG), bars = new Paint(),
            track = new Paint(Paint.ANTI_ALIAS_FLAG), arc = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF ring = new RectF();
        Overlay() {
            super(c.a);
            stroke.setStyle(Paint.Style.STROKE); stroke.setStrokeWidth(c.dp(3)); stroke.setStrokeJoin(Paint.Join.ROUND);
            stroke.setColor(c.p.primary);
            fill.setColor((c.p.primary & 0x00FFFFFF) | 0x33000000);
            bars.setColor(Color.BLACK);
            track.setStyle(Paint.Style.STROKE); track.setStrokeWidth(c.dp(5)); track.setColor(0x66FFFFFF);
            arc.setStyle(Paint.Style.STROKE); arc.setStrokeWidth(c.dp(5)); arc.setStrokeCap(Paint.Cap.ROUND); arc.setColor(c.p.ok);
        }
        @Override protected void onDraw(Canvas cv) {
            float vw = getWidth(), vh = getHeight();
            float[] cs = cam.content();
            float k = Math.min(vw / cs[0], vh / cs[1]);
            float w = cs[0] * k, h = cs[1] * k, ox = (vw - w) / 2, oy = (vh - h) / 2;
            if (cameraCard.getVisibility() == VISIBLE) {   // letterbox bars in black, like a camera viewfinder
                if (oy > 0) { cv.drawRect(0, 0, vw, oy, bars); cv.drawRect(0, oy + h, vw, vh, bars); }
                if (ox > 0) { cv.drawRect(0, 0, ox, vh, bars); cv.drawRect(ox + w, 0, vw, vh, bars); }
            }
            float[] q = smooth;
            if (q == null) return;
            path.reset();
            for (int i = 0; i < 4; i++) {
                float x = ox + q[i * 2] * w, y = oy + q[i * 2 + 1] * h;
                if (i == 0) path.moveTo(x, y); else path.lineTo(x, y);
            }
            path.close();
            // auto capture: the outline turns green while it holds still and a ring in its middle fills up to the shot
            float f = autoOn && armed && !shooting ? Math.min(1f, steadyFor(SystemClock.uptimeMillis()) / (float) STEADY_MS) : 0f;
            stroke.setColor(f >= 0.25f ? c.p.ok : c.p.primary);
            cv.drawPath(path, fill);
            cv.drawPath(path, stroke);
            if (f < 0.1f) { if (f > 0) postInvalidateOnAnimation(); return; }
            float cx = ox + (q[0] + q[2] + q[4] + q[6]) / 4 * w, cy = oy + (q[1] + q[3] + q[5] + q[7]) / 4 * h, r = c.dp(22);
            ring.set(cx - r, cy - r, cx + r, cy + r);
            cv.drawOval(ring, track);
            cv.drawArc(ring, -90, 360 * f, false, arc);
            if (f < 1) postInvalidateOnAnimation();
        }
    }

    /** Round shutter: filled disc inside a ring. */
    private final class Shutter extends View {
        private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG), disc = new Paint(Paint.ANTI_ALIAS_FLAG);
        Shutter() {
            super(c.a);
            ring.setStyle(Paint.Style.STROKE); ring.setStrokeWidth(c.dp(4)); ring.setColor(c.p.primary);
            disc.setColor(c.p.primary);
            setClickable(true);
        }
        @Override protected void onDraw(Canvas cv) {
            float r = Math.min(getWidth(), getHeight()) / 2f, cx = getWidth() / 2f, cy = getHeight() / 2f;
            cv.drawCircle(cx, cy, r - c.dp(2), ring);
            cv.drawCircle(cx, cy, r - c.dp(9), disc);
        }
    }
}
