package cn.blockforge.generated.goetysupreme.debug;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

/**
 * 玩家生物仆从的「魔杖施法」决策日志，独立写 {@code logs/goety_supreme-wand.log}。
 *
 * <p>目的：把 {@code PlayerMobWandSpellGoal.canUse()} 的每一道闸门、
 * {@code PlayerMobWandFocusPicker.pickFocus()} 的每一级优先级——也就是「它到底凭什么
 * 判断该不该施法、选哪个法术」——原样打出来，方便定位「为什么它不施法 / 选错法术」。</p>
 *
 * <p>量控制：{@code canUse} 只在结论或原因**变化**时记一行（每 tick 都被
 * {@code GoalSelector} 调一次，不能无脑刷）；施法与选法术是事件驱动；
 * 状态每 20 刻一行。上限 4000 行 / 30 分钟。</p>
 */
public final class WandCastProbe {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    private static final String FILE_NAME = "goety_supreme-wand.log";
    private static final int LINE_CAP = 4000;
    private static final long WINDOW_MS = 30L * 60L * 1000L;

    private static final Object LOCK = new Object();

    /**
     * 默认关闭。
     *
     * <p>这个探针的 {@link #log(String)} 会在 tick 线程里同步写盘（{@code Files.writeString}
     * + {@code LOGGER.info}），而玩家生物仆从的施法链路调用点有 30 多处——默认开启等于
     * 正式游戏里每刻都在做文件 IO。调试时手动改成 {@code true} 即可（有 30 分钟窗口
     * 和 4000 行上限自动收尾）。</p>
     */
    private static volatile boolean enabled = false;
    private static volatile long deadlineMillis = System.currentTimeMillis() + WINDOW_MS;
    private static volatile int written;

    /** 每个实体上一次 canUse 的「结果|原因」。多只仆从共用同一个静态时会被互相覆盖、每刻刷屏。 */
    private static final java.util.Map<java.util.UUID, String> LAST_CAN_USE =
            new java.util.concurrent.ConcurrentHashMap<>();

    private WandCastProbe() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    /**
     * canUse 的判定结果。
     *
     * @param entityId 实体 UUID（多只仆从各自独立比较）
     * @param reason   走到哪个 return / 哪道闸门
     * @param result   该闸门的返回值
     */
    public static void canUse(java.util.UUID entityId, String reason, boolean result) {
        String key = result + "|" + reason;
        String previous = LAST_CAN_USE.put(entityId, key);
        if (key.equals(previous)) {
            return;
        }
        log("[canUse] " + shortId(entityId) + " " + (result ? "TRUE " : "FALSE") + " <- " + reason);
    }

    /** UUID 只留前 8 位，日志好读。 */
    public static String shortId(java.util.UUID id) {
        return id == null ? "?" : id.toString().substring(0, 8);
    }

    /** 选法术时命中的优先级层级。 */
    public static void pick(String stage, String focus) {
        log("[pick] " + stage + " -> " + focus);
    }

    /** 施法尝试 / 结果。 */
    public static void cast(String message) {
        log("[cast] " + message);
    }

    /** 状态机采样。 */
    public static void state(String message) {
        log("[state] " + message);
    }

    public static void log(String message) {
        expireIfNeeded();
        if (!enabled) {
            return;
        }
        String line = "[" + LocalTime.now().format(TIME) + "] " + message;
        synchronized (LOCK) {
            written++;
            if (written >= LINE_CAP) {
                enabled = false;
                LOGGER.warn("[WandCastProbe] 日志达到 {} 行，自动关闭。", LINE_CAP);
            }
        }
        LOGGER.info("[WandCastProbe] {}", message);
        Path path = logFile();
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, line + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            LOGGER.warn("[WandCastProbe] 写日志失败：{}", e.toString());
        }
    }

    private static void expireIfNeeded() {
        if (enabled && deadlineMillis > 0L && System.currentTimeMillis() > deadlineMillis) {
            enabled = false;
            log("[到时自动关闭]");
        }
    }

    public static Path logFile() {
        return FMLPaths.GAMEDIR.get().resolve("logs").resolve(FILE_NAME);
    }
}
