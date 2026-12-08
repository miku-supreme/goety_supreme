# Goety Supreme

仓库地址：<https://github.com/miku-supreme/goety_supreme>

基于 **Minecraft 1.20.1 + Forge** 的 Goety 扩展模组，为 Goety 增添了一整套「仆从 / 使徒 / Boss」内容与战斗机制，
并附带一个独立的凋灵风暴子模组。

> 本仓库只包含本模组**自己的**源码与资源。
> 出于版权原因，`libs/` 下的第三方模组 jar、`ref/` 下的反编译参考代码都不包含在内。

## 内容概览

- **镶星仆从体系**：僵尸、骷髅、末影人仆从可被给予狂暴之星，获得通用强化（攻击力、血量、护甲与韧性提升）与各自的专属技能。
- **狂暴红石巨兽**：给 Goety 的红石巨兽喂狂暴之星后，整套骨架动作换成作者上传的《红石巨兽》模型动画（待机 / 走路 / 重击 / 死亡等全部替换），贴图直接用 Goety 原版红石巨兽材质，并追加重型粉碎、单手拍地、怒吼、喷射、龙车、红石怪、对空炮、擦桌子八个技能（判定刻与动画逐帧对齐；r1707 起单手拍地 / 擦桌子 / 怒吼三段换成作者新做的动作，也就是单手二连击 / 单手掀地 / 咆哮，不新增技能；待命坐下 / 起身仍用 Goety 原版动作衔接）。
  - 末影人仆从「瞬移连击」：目标进入约 22.6 格触发，检索 64 格内所有非友方活体逐个瞬移攻击；连击结束后 1 秒内若发现新目标会自动追加一轮（至多额外 16 个），冷却 60 秒。
  - 狂暴之星镶嵌：镶星个体胸口会嵌一颗狂暴之星，死亡后星星缓缓升起并飞向主人。
- **召唤师 / 使徒 / 等多种自定义生物**，以及配套的法术焦点、聚晶、贴图与音效。
- **凋灵风暴（Wither Storm）** 独立子模组：单独一个 `goety_storm` jar，依赖主模组。

## 文档

| 文档 | 内容 |
| --- | --- |
| [架构说明.md](架构说明.md) | 代码地图：各文件分别负责什么、核心机制的调用链、Mixin 清单 |
| [代码质量自查.md](代码质量自查.md) | 可复现的质量数据、已知问题与整改计划 |
| [性能与架构审计-r2.md](性能与架构审计-r2.md) | 本轮全局审计：已修复的重复/热路径、未修项的原因与替代方案、可复现的扫描工具 |
| [GITHUB_上传指南.md](GITHUB_上传指南.md) | 把本工程上传到 GitHub 的步骤 |

> 想知道这个模组**改了原版 / 其它模组的什么行为**，直接读
> `src/main/java/cn/blockforge/generated/forge1201goety/mixin/` 下的 82 个类，
> 以及《架构说明.md》第 5 节。

## 环境要求

| 项目 | 版本 |
| --- | --- |
| Minecraft | 1.20.1 |
| Forge | 47.4.0（`loaderVersion [47,)`） |
| Java | 17 |
| Goety（必需） | 2.5.56.0 及以上（开发基线 2.5.59.2） |

可选软依赖（未安装时相关内容整块不注册，不影响启动）：

- Mutant Monsters 8.0.3+（突变生物仆从、可憎雪傀儡、巨锤 / 碎冰 / 影移聚晶）
- PuzzlesLib（跟随 Mutant Monsters）
- 村民模组 / jerotes（J 村联动内容，开发基线 1.3.4）
- Goety: Cataclysm / Ominous（诡厄灾变 / 凶兆联动，按类名字符串挂 Mixin）
- Jade

## 从源码构建

本仓库**不包含**第三方模组 jar。克隆后请自行准备依赖，放入工程根目录的 `libs/`：

```
libs/goety-2.5.59.2.jar
libs/MutantMonsters-v8.0.8-1.20.1-Forge.jar
libs/PuzzlesLib-v8.1.33-1.20.1-Forge.jar
libs/Jade-1.20.1-Forge-11.13.3.jar
libs/jerotes-1.20.1-1.3.4.jar
```

然后使用本机 **Gradle 8.x** 构建（工程未内置 Gradle Wrapper）：

```bash
gradle build
```

产物：

- `build/libs/goety_supreme-<版本>.jar` —— 主模组
- `build/libs/goety_storm-0.1.1.jar` —— 凋灵风暴子模组

## 安装

把构建出的 jar 放进 `.minecraft/mods/`，并确保已安装上面列出的必需前置（Goety）。
客户端与服务端都需要安装。

## 许可

本项目采用 **MIT License**，详见 [LICENSE](LICENSE)。

第三方模组（Goety、Mutant Monsters、PuzzlesLib、Jade、jerotes 等）版权归各自作者所有，本项目与它们没有隶属关系。
