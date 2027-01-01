package com.griefkit.gifhud;

import com.ibasco.image.gif.GifFrame;
import com.ibasco.image.gif.GifImageReader;
import net.minecraft.client.texture.NativeImage;
import com.griefkit.GriefKit;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Animated GIF HUD element ported from kawaii-addon.
 * Plays the four bundled GIFs (America, Exploit, Phoenix, Radar)
 * with adjustable playback speed and an optional random shuffle mode.
 */
public class GifHud extends HudElement {
    public static final HudGroup GROUP = new HudGroup("RARA GIFs");
    public static final HudElementInfo<GifHud> INFO = new HudElementInfo<>(
        GROUP,
        "gif",
        "Displays an animated GIF.",
        GifHud::new
    );

    private static final String ASSET_ROOT = "/assets/hunterbuddy/gif/";
    /** Each HUD element registers its own texture id so two GIF elements never close each other's texture. */
    private static final AtomicInteger NEXT_INSTANCE_ID = new AtomicInteger();
    private final int instanceId = NEXT_INSTANCE_ID.incrementAndGet();

    public enum GifChoice {
        AMERICA("america.gif", "America"),
        EXPLOIT("exploit.gif", "Exploit"),
        PHOENIX("frat-on-top-phoenix-anarchy.gif", "Phoenix"),
        RADAR("radar-atc.gif", "Radar");

        private final String file;
        private final String displayName;

        GifChoice(String file, String displayName) {
            this.file = file;
            this.displayName = displayName;
        }

        public String file() {
            return file;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    private final SettingGroup sg = settings.getDefaultGroup();

    private final Setting<Double> size = sg.add(new DoubleSetting.Builder()
        .name("size")
        .description("Base scale of the GIF.")
        .defaultValue(1.0)
        .min(0.25)
        .max(10.0)
        .sliderRange(0.25, 10.0)
        .decimalPlaces(2)
        .build()
    );

    private final Setting<Double> width = sg.add(new DoubleSetting.Builder()
        .name("width")
        .description("Stretch the GIF on the X axis.")
        .defaultValue(2.0)
        .min(0.5)
        .max(10.0)
        .sliderRange(0.5, 10.0)
        .decimalPlaces(1)
        .build()
    );

    private final Setting<Double> height = sg.add(new DoubleSetting.Builder()
        .name("height")
        .description("Stretch the GIF on the Y axis.")
        .defaultValue(2.0)
        .min(0.5)
        .max(10.0)
        .sliderRange(0.5, 10.0)
        .decimalPlaces(1)
        .build()
    );

    private final Setting<Double> speed = sg.add(new DoubleSetting.Builder()
        .name("speed")
        .description("Playback speed multiplier (2.0 = twice as fast).")
        .defaultValue(1.0)
        .min(0.1)
        .max(5.0)
        .sliderRange(0.1, 5.0)
        .decimalPlaces(2)
        .build()
    );

    private final Setting<Boolean> random = sg.add(new BoolSetting.Builder()
        .name("random")
        .description("Randomly cycles through all GIFs, picking a new one each loop.")
        .defaultValue(false)
        .build()
    );

    private final Setting<GifChoice> mode = sg.add(new EnumSetting.Builder<GifChoice>()
        .name("gif")
        .description("The GIF to display.")
        .defaultValue(GifChoice.AMERICA)
        .visible(() -> !random.get())
        .build()
    );

    private final Random rng = new Random();
    private GifChoice randomChoice;
    private GifChoice activeChoice;

    private Identifier textureId;
    private String currentFile;
    private NativeImageBackedTexture texture;
    private boolean loaded;
    private boolean loadFailed;
    private int frameIndex;
    private long frameDeadline;
    private int gifWidth;
    private int gifHeight;

    private final List<int[]> frames = new ArrayList<>();
    private final List<Integer> frameDelaysMs = new ArrayList<>();

    public GifHud() {
        super(INFO);
    }

    @Override
    public void render(HudRenderer renderer) {
        GifChoice choice = random.get() ? pickRandomChoice() : mode.get();
        activeChoice = choice;
        String file = choice.file();
        if (!file.equals(currentFile)) {
            reset();
            currentFile = file;
        }

        double n = size.get();
        setSize(64.0 * n * width.get(), 64.0 * n * height.get());

        if (!loaded && !loadFailed) load(file);
        if (loadFailed || textureId == null || texture == null) return;

        tick();
        renderer.texture(textureId, x, y, getWidth(), getHeight(), Color.WHITE);
    }

    private void reset() {
        if (textureId != null) {
            try {
                MinecraftClient.getInstance().getTextureManager().destroyTexture(textureId);
            } catch (Exception ignored) {
                // Texture may already be gone (resource reload / world unload).
            }
        }
        if (texture != null) {
            try {
                texture.close();
            } catch (Exception ignored) {
            }
            texture = null;
        }
        textureId = null;
        frames.clear();
        frameDelaysMs.clear();
        frameIndex = 0;
        frameDeadline = 0L;
        loaded = false;
        loadFailed = false;
    }

    private void load(String file) {
        String gifPath = ASSET_ROOT + file;
        Identifier id = Identifier.of("hunterbuddy", "gif/" + instanceId + "/" + file);
        try (InputStream in = GifHud.class.getResourceAsStream(gifPath)) {
            if (in == null) throw new IOException("Couldn't find " + gifPath + " on the classpath");

            try (GifImageReader reader = new GifImageReader(in, true)) {
                gifWidth = reader.getMetadata().getWidth();
                gifHeight = reader.getMetadata().getHeight();

                while (reader.hasRemaining()) {
                    GifFrame frame = reader.read();
                    if (frame == null) continue;

                    frames.add(frame.getData());

                    int centiseconds = frame.getDelay();
                    if (centiseconds < 2) centiseconds = 10;
                    frameDelaysMs.add(centiseconds * 10);
                }
            }

            if (frames.isEmpty()) throw new IOException("No frames decoded from " + gifPath);

            NativeImage image = new NativeImage(NativeImage.Format.RGBA, gifWidth, gifHeight, false);
            writeFrame(image, 0);

            texture = createTexture(image);
            MinecraftClient.getInstance().getTextureManager().registerTexture(id, texture);

            textureId = id;
            frameIndex = 0;
            double sp = Math.max(0.05, speed.get());
            frameDeadline = System.currentTimeMillis() + Math.max(16L, (long) (frameDelaysMs.get(0) / sp));
            loaded = true;
        } catch (Exception e) {
            GriefKit.LOG.warn("Failed to load GIF HUD asset {}", gifPath, e);
            reset();
            currentFile = file;
            loadFailed = true;
        }
    }

    /**
     * Constructs a NativeImageBackedTexture across Minecraft versions.
     * 1.21.1 uses {@code (NativeImage)}, while 1.21.11 uses
     * {@code (Supplier<String>, NativeImage)}. Reflecting avoids version-specific
     * source branches that the active Stonecutter version does not preprocess.
     */
    @SuppressWarnings("unchecked")
    private static NativeImageBackedTexture createTexture(NativeImage image) {
        try {
            for (java.lang.reflect.Constructor<?> constructor : NativeImageBackedTexture.class.getConstructors()) {
                Class<?>[] params = constructor.getParameterTypes();
                if (params.length == 1 && params[0] == NativeImage.class) {
                    return (NativeImageBackedTexture) constructor.newInstance(image);
                }
                if (params.length == 2 && params[1] == NativeImage.class
                    && (params[0] == String.class || params[0] == java.util.function.Supplier.class)) {
                    Object name = params[0] == String.class ? "rara-gif" : (java.util.function.Supplier<String>) () -> "rara-gif";
                    return (NativeImageBackedTexture) constructor.newInstance(name, image);
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("No compatible NativeImageBackedTexture constructor", e);
        }
        throw new IllegalStateException("No compatible NativeImageBackedTexture constructor");
    }

    private void tick() {
        if (frames.size() <= 1 || texture == null) return;

        NativeImage image = texture.getImage();
        if (image == null) {
            // The texture was closed outside this element (resource reload, or an old duplicate id).
            // Drop the stale state so the next frame reloads cleanly instead of crashing in writeFrame.
            reset();
            currentFile = null;
            return;
        }

        long now = System.currentTimeMillis();
        if (now < frameDeadline) return;

        frameIndex++;
        if (frameIndex >= frames.size()) {
            frameIndex = 0;
            if (random.get()) {
                // Force a random switch on the next render once this loop finishes.
                randomChoice = null;
                frameDeadline = now;
                return;
            }
        }
        writeFrame(image, frameIndex);
        texture.upload();
        double sp = Math.max(0.05, speed.get());
        frameDeadline = now + Math.max(16L, (long) (frameDelaysMs.get(frameIndex) / sp));
    }

    private GifChoice pickRandomChoice() {
        if (randomChoice != null) return randomChoice;
        GifChoice[] all = GifChoice.values();
        GifChoice previous = activeChoice != null ? activeChoice : mode.get();
        GifChoice next = all[rng.nextInt(all.length)];
        if (all.length > 1) {
            int guard = 0;
            while (next == previous && guard++ < 8) {
                next = all[rng.nextInt(all.length)];
            }
        }
        randomChoice = next;
        return next;
    }

    private void writeFrame(NativeImage image, int index) {
        if (image == null || index < 0 || index >= frames.size()) return;
        int[] data = frames.get(index);
        if (data == null || data.length < gifWidth * gifHeight) return;
        for (int py = 0; py < gifHeight; py++) {
            for (int px = 0; px < gifWidth; px++) {
                image.setColor(px, py, toAbgr(data[py * gifWidth + px]));
            }
        }
    }

    private static int toAbgr(int argb) {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        return (a << 24) | (b << 16) | (g << 8) | r;
    }
}
