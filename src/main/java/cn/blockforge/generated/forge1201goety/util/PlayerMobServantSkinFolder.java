package cn.blockforge.generated.goetysupreme.util;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import cn.blockforge.generated.goetysupreme.GeneratedMod;

@OnlyIn(Dist.CLIENT)
public final class PlayerMobServantSkinFolder {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static final String FOLDER_NAME = "player_mob_skins";

    private static final String LEGACY_FOLDER_NAME = "player_mob_servant_skins";

    private static final String NAMESPACE = "player_mob_skins";

    private static final String PACK_NAMESPACE = "player_mobs";

    private static final long RESCAN_INTERVAL_MILLIS = 30000L;

    private static final long PACK_RESCAN_INTERVAL_MILLIS = 30000L;

    private static final String DEFAULT_KEY = "default";

    private static final List<String> PACK_ROOTS =
            List.of("skins", "textures/skins", "textures/entity/skins");

    private static final Map<String, ResourceLocation> BY_EXACT = new ConcurrentHashMap<>();

    private static final Map<String, ResourceLocation> BY_LOWER = new ConcurrentHashMap<>();

    private static final Map<String, ResourceLocation> CACHE = new ConcurrentHashMap<>();

    private static final Map<String, Long> STAMPS = new ConcurrentHashMap<>();

    private static final Set<ResourceLocation> REGISTERED = ConcurrentHashMap.newKeySet();

    private static final Map<String, ResourceLocation> PACK_BY_LOWER = new ConcurrentHashMap<>();

    private static volatile long lastScanMillis;

    private static volatile long lastPackScanMillis;

    private static volatile boolean autoScanDone;

    /** 后台扫描是否正在进行（避免重复提交）。 */
    private static volatile boolean scanInFlight;

    /** 一次后台扫描的产物：图片已在后台解码好，只等主线程注册纹理。 */
    private record ScannedSkin(String fileName, String stem, String lower, long stamp, NativeImage image) {
    }

    private PlayerMobServantSkinFolder() {
    }

    public static Path folder() {
        return FMLPaths.CONFIGDIR.get().resolve(GeneratedMod.MOD_ID).resolve(FOLDER_NAME);
    }

    private static Path legacyFolder() {
        return FMLPaths.CONFIGDIR.get().resolve(LEGACY_FOLDER_NAME);
    }

    public static void ensureFolder() {
        Path dir = folder();
        try {
            Files.createDirectories(dir);
            migrateLegacy(dir);
            Path readme = dir.resolve("README.txt");
            if (!Files.exists(readme)) {
                Files.writeString(readme, readmeText());
            }
        } catch (IOException e) {
            LOGGER.warn("[goety_supreme] 创建玩家生物仆从皮肤文件夹失败：{}（{}）", dir, e.toString());
        }
    }

    private static void migrateLegacy(Path target) {
        Path legacy = legacyFolder();
        if (!Files.isDirectory(legacy)) {
            return;
        }
        try (Stream<Path> list = Files.list(legacy)) {
            for (Path file : list.filter(Files::isRegularFile).toList()) {
                String fileName = file.getFileName().toString();
                if (!fileName.toLowerCase(Locale.ROOT).endsWith(".png")) {
                    continue;
                }
                Path destination = target.resolve(fileName);
                if (Files.exists(destination)) {
                    continue;
                }
                try {
                    Files.copy(file, destination);
                    LOGGER.info("[goety_supreme] 已把旧皮肤 {} 迁移到 {}", fileName, destination);
                } catch (IOException e) {
                    LOGGER.warn("[goety_supreme] 迁移旧皮肤 {} 失败：{}", fileName, e.toString());
                }
            }
        } catch (IOException e) {
            LOGGER.warn("[goety_supreme] 扫描旧皮肤文件夹失败：{}（{}）", legacy, e.toString());
        }
    }

    public static void openFolder() {
        ensureFolder();
        Path dir = folder();
        try {
            Util.getPlatform().openFile(dir.toFile());
        } catch (Throwable t) {
            LOGGER.warn("[goety_supreme] 打开玩家生物仆从皮肤文件夹失败：{}（{}）", dir, t.toString());
        }
    }

    public static ResourceLocation textureFor(String name) {
        String key = name == null ? "" : name.trim();
        if (key.isEmpty()) {
            return null;
        }
        refresh(false);
        ResourceLocation exact = BY_EXACT.get(key);
        if (exact != null) {
            return exact;
        }
        return BY_LOWER.get(key.toLowerCase(Locale.ROOT));
    }

    public static ResourceLocation packTextureFor(String name) {
        String key = name == null ? "" : name.trim();
        if (key.isEmpty()) {
            return null;
        }
        refreshPackIndex(false);
        return PACK_BY_LOWER.get(key.toLowerCase(Locale.ROOT));
    }

    public static ResourceLocation defaultTexture() {
        refresh(false);
        ResourceLocation exact = BY_EXACT.get(DEFAULT_KEY);
        return exact != null ? exact : BY_LOWER.get(DEFAULT_KEY);
    }

    public static int skinCount() {
        refresh(false);
        return BY_EXACT.size();
    }

    public static List<String> skinNames() {
        refresh(false);
        List<String> names = new ArrayList<>(BY_EXACT.keySet());
        names.sort(Comparator.comparing((String name) -> name.toLowerCase(Locale.ROOT))
                .thenComparing(Comparator.naturalOrder()));
        return names;
    }

    public static void forceRescan() {
        refresh(true);
        refreshPackIndex(true);
        // 皮肤缓存清掉，渲染器下次会按新文件重新解析
        cn.blockforge.generated.goetysupreme.renderer.PlayerMobServantRenderer.clearNamedSkinCache();
    }

    public static void autoScan() {
        if (autoScanDone) {
            return;
        }
        autoScanDone = true;
        refresh(true);
    }

    public static void resetAutoScanFlag() {
        autoScanDone = false;
    }

    private static String readmeText() {
        return """
                玩家生物仆从 · 皮肤文件夹
                ================================

                路径：config/goety_supreme/player_mob_skins/
                旧版本目录 config/player_mob_servant_skins/ 里的 PNG 会在启动时自动复制到这里（旧目录保留）。

                把 PNG 皮肤直接扔进这个文件夹就能用，不需要做资源包、也不用重启游戏：
                每次进游戏（启动客户端）时会自动扫描一次这个文件夹；
                之后再改图 / 加图 / 删图，敲 /servant_skins rescan 立刻重扫即可。

                命名规则
                --------
                文件名（去掉 .png）就是仆从名，要和配置里的名单对得上：
                    mireyni.png        -> 名字为 mireyni 的仆从
                    baicha_yoyo.png    -> 名字为 baicha_yoyo 的仆从
                    default.png        -> 名字没对上时的兜底皮肤（可选）

                大小写：文件名与仆从名不要求完全一致，忽略大小写也能匹配；
                但同名多个文件仅大小写不同时，只认完全一致的那个，忽略大小写兜底会关闭。

                名单在 config/goety_supreme/servants.toml 的 "Mob Names" 里。
                游戏里敲指令 /servant_skins 就能直接打开这个文件夹
                （/servant_skins rescan 立刻重扫，/servant_skins path 只看路径）。

                贴图规格
                --------
                与原版玩家皮肤一致：64x64（细手臂也支持 64x32 的旧格式）。
                第二层（帽子 / 外套 / 袖子 / 裤腿）照常画在同一张图上即可。

                优先级
                ------
                主人皮肤（copy_owner_skin 打开时）> 本文件夹里的对应名字 > 本文件夹的 default.png
                > 资源包里的皮肤 > 配置项 skin 指定的默认皮肤。
                """;
    }

    private static void refresh(boolean force) {
        long now = System.currentTimeMillis();
        if (!force && lastScanMillis != 0L && now - lastScanMillis < RESCAN_INTERVAL_MILLIS) {
            return;
        }
        lastScanMillis = now;
        if (force) {
            // /servant_skins rescan 或启动：同步走完，让玩家立刻看到结果
            applyScan(scanSkins());
        } else {
            scanInBackground();
        }
    }

    /** 后台：列文件 + 查时间戳 + 把变过的 PNG 解码成 NativeImage。主线程零磁盘 IO。 */
    private static void scanInBackground() {
        if (scanInFlight) {
            return;
        }
        scanInFlight = true;
        Util.backgroundExecutor().execute(() -> {
            List<ScannedSkin> scanned;
            try {
                scanned = scanSkins();
            } catch (Throwable t) {
                LOGGER.warn("[goety_supreme] 后台扫描玩家生物仆从皮肤失败：{}", t.toString());
                scanInFlight = false;
                return;
            }
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft == null) {
                closeImages(scanned);
                scanInFlight = false;
                return;
            }
            minecraft.execute(() -> {
                try {
                    applyScan(scanned);
                } catch (Throwable t) {
                    LOGGER.warn("[goety_supreme] 应用玩家生物仆从皮肤失败：{}", t.toString());
                } finally {
                    scanInFlight = false;
                }
            });
        });
    }

    private static List<Path> listSkinFiles() {
        Path dir = folder();
        if (!Files.isDirectory(dir)) {
            ensureFolder();
        }
        if (!Files.isDirectory(dir)) {
            return List.of();
        }
        try (Stream<Path> list = Files.list(dir)) {
            return list.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png"))
                    .sorted(Comparator.comparing((Path path) ->
                                    path.getFileName().toString().toLowerCase(Locale.ROOT))
                            .thenComparing(path -> path.getFileName().toString()))
                    .toList();
        } catch (IOException e) {
            LOGGER.warn("[goety_supreme] 扫描玩家生物仆从皮肤文件夹失败：{}（{}）", dir, e.toString());
            return List.of();
        }
    }

    /** 只读文件系统与解码图片，不碰纹理管理器（可以在后台线程跑）。 */
    private static List<ScannedSkin> scanSkins() {
        List<ScannedSkin> result = new ArrayList<>();
        for (Path file : listSkinFiles()) {
            String fileName = file.getFileName().toString();
            String stem = fileName.substring(0, fileName.length() - 4);
            if (stem.isEmpty()) {
                continue;
            }
            String lower = stem.toLowerCase(Locale.ROOT);
            if (!ResourceLocation.isValidPath(lower)) {
                LOGGER.warn("[goety_supreme] 皮肤文件名 {} 不能当作仆从名（只能用小写字母、数字、_ . -），已跳过。",
                        fileName);
                continue;
            }
            long stamp;
            try {
                stamp = Files.getLastModifiedTime(file).toMillis();
            } catch (IOException e) {
                continue;
            }
            ResourceLocation cached = CACHE.get(fileName);
            Long cachedStamp = STAMPS.get(fileName);
            NativeImage image = null;
            if (cached == null || cachedStamp == null || cachedStamp.longValue() != stamp) {
                try (InputStream in = Files.newInputStream(file)) {
                    image = NativeImage.read(in);
                } catch (IOException e) {
                    LOGGER.warn("[goety_supreme] 读取皮肤 {} 失败：{}", file, e.toString());
                    continue;
                }
            }
            result.add(new ScannedSkin(fileName, stem, lower, stamp, image));
        }
        return result;
    }

    /** 主线程：把扫描结果应用成纹理（DynamicTexture 必须在渲染线程创建）。 */
    private static void applyScan(List<ScannedSkin> scanned) {
        TextureManager textures = Minecraft.getInstance().getTextureManager();
        if (textures == null) {
            closeImages(scanned);
            return;
        }
        Map<String, ResourceLocation> exact = new LinkedHashMap<>();
        Map<String, Long> stamps = new LinkedHashMap<>();
        Map<String, List<String>> groups = new LinkedHashMap<>();
        Set<String> seenFiles = new HashSet<>();
        for (ScannedSkin skin : scanned) {
            seenFiles.add(skin.fileName());
            ResourceLocation cached = CACHE.get(skin.fileName());
            Long cachedStamp = STAMPS.get(skin.fileName());
            ResourceLocation resolved;
            if (skin.image() == null && cached != null && cachedStamp != null
                    && cachedStamp.longValue() == skin.stamp()) {
                resolved = cached;
            } else {
                resolved = register(skin, textures, cached);
                if (resolved == null) {
                    resolved = cached;
                }
            }
            if (resolved == null) {
                continue;
            }
            CACHE.put(skin.fileName(), resolved);
            stamps.put(skin.fileName(), skin.stamp());
            exact.put(skin.stem(), resolved);
            groups.computeIfAbsent(skin.lower(), key -> new ArrayList<>()).add(skin.stem());
        }

        for (String fileName : new ArrayList<>(CACHE.keySet())) {
            if (seenFiles.contains(fileName)) {
                continue;
            }
            ResourceLocation removed = CACHE.remove(fileName);
            STAMPS.remove(fileName);
            if (removed != null && !exact.containsValue(removed) && REGISTERED.remove(removed)) {
                textures.release(removed);
            }
        }
        Set<ResourceLocation> used = new HashSet<>(exact.values());
        for (ResourceLocation location : new ArrayList<>(REGISTERED)) {
            if (used.contains(location)) {
                continue;
            }
            REGISTERED.remove(location);
            textures.release(location);
        }

        Map<String, ResourceLocation> byLower = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> entry : groups.entrySet()) {
            if (entry.getValue().size() != 1) {
                LOGGER.info("[goety_supreme] 皮肤名 {} 存在多个仅大小写不同的文件，忽略大小写兜底已关闭（完全一致仍可用）。",
                        entry.getKey());
                continue;
            }
            ResourceLocation location = exact.get(entry.getValue().get(0));
            if (location != null) {
                byLower.put(entry.getKey(), location);
            }
        }

        BY_EXACT.clear();
        BY_EXACT.putAll(exact);
        BY_LOWER.clear();
        BY_LOWER.putAll(byLower);
        STAMPS.clear();
        STAMPS.putAll(stamps);
    }

    private static void closeImages(List<ScannedSkin> scanned) {
        for (ScannedSkin skin : scanned) {
            if (skin.image() != null) {
                skin.image().close();
            }
        }
    }

    private static ResourceLocation register(ScannedSkin skin, TextureManager textures,
            ResourceLocation previous) {
        NativeImage image = skin.image();
        if (image == null) {
            return previous;
        }
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(NAMESPACE,
                skin.lower() + "_" + Integer.toUnsignedString(skin.stem().hashCode(), 36) + "_" + skin.stamp());
        try {
            DynamicTexture texture = new DynamicTexture(image);
            texture.setFilter(false, false);
            if (previous != null && REGISTERED.remove(previous)) {
                textures.release(previous);
            }
            if (REGISTERED.remove(location)) {
                textures.release(location);
            }
            textures.register(location, texture);
            REGISTERED.add(location);
            LOGGER.info("[goety_supreme] 已从外置文件夹载入皮肤 {}（{}x{}）-> {}",
                    skin.fileName(), image.getWidth(), image.getHeight(), location);
            return location;
        } catch (Throwable t) {
            image.close();
            LOGGER.warn("[goety_supreme] 注册皮肤 {} 失败：{}", skin.fileName(), t.toString());
            return null;
        }
    }

    private static void refreshPackIndex(boolean force) {
        long now = System.currentTimeMillis();
        if (!force && lastPackScanMillis != 0L && now - lastPackScanMillis >= 0L
                && now - lastPackScanMillis < PACK_RESCAN_INTERVAL_MILLIS) {
            return;
        }
        lastPackScanMillis = now;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return;
        }
        ResourceManager resources = minecraft.getResourceManager();
        if (resources == null) {
            return;
        }
        Map<String, List<ResourceLocation>> groups = new HashMap<>();
        for (String root : PACK_ROOTS) {
            try {
                for (ResourceLocation location : resources.listResources(root,
                        candidate -> candidate.getPath().toLowerCase(Locale.ROOT).endsWith(".png")).keySet()) {
                    String namespace = location.getNamespace();
                    if (!PACK_NAMESPACE.equals(namespace) && !GeneratedMod.MOD_ID.equals(namespace)) {
                        continue;
                    }
                    String path = location.getPath();
                    int slash = path.lastIndexOf('/');
                    if (slash < 0 || path.length() - slash <= 5) {
                        continue;
                    }
                    String stem = path.substring(slash + 1, path.length() - 4);
                    if (stem.isEmpty()) {
                        continue;
                    }
                    groups.computeIfAbsent(stem.toLowerCase(Locale.ROOT), key -> new ArrayList<>()).add(location);
                }
            } catch (RuntimeException ignored) {
            }
        }
        PACK_BY_LOWER.clear();
        for (Map.Entry<String, List<ResourceLocation>> entry : groups.entrySet()) {
            if (entry.getValue().size() == 1) {
                PACK_BY_LOWER.put(entry.getKey(), entry.getValue().get(0));
            }
        }
    }
}
