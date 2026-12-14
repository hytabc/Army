# 兼容性矩阵

此矩阵只记录实际验证状态。产品设计目标不代表已经兼容。

| 目标 | 版本/环境 | 状态 | 已验证内容 | 待验证内容 |
| --- | --- | --- | --- | --- |
| 主机 Java | Azul Zulu OpenJDK 25.0.5.1，macOS arm64 | 【✅】已检测 | `java -version`、`javac -version`；本机 Gradle 8.14.4 可在临时 Gradle 用户目录下启动并报告 Java 25 | Cleanroom、Minecraft 和模组构建/运行 |
| Cleanroom | Minecraft 1.12.2；Cleanroom 0.7.14-alpha、Java major 25、CleanroomGradle settings plugin 0.22.0、Gradle 9.8.1；官方模板 commit `1863fbb4267f2318ee5b3c8e137605c8b8c92c37` | 【❌】部分验证 | 模板配置已迁入；Gradle 9.8.1 `build` 与 5 项 ArmyWorldData 测试成功；服务端加载 Army、注册 `army:soldier`、`army:building`、`army:main_core` 和网络消息并进入世界；服务端代理边界通过；macOS Mojang natives classifier 镜像已配置 | 客户端图形启动（SDL 无可用视频设备）；游戏内放置、实体渲染、网络命令和存档重载 |
| Forge 1.12.2 | 目标兼容层 | 【❌】未验证 | 尚无项目代码 | 本模组和目标模组的加载组合 |
| Immersive Engineering | 1.12.2 目标版本待锁定 | 【❌】未验证 | 仅列入产品规划 | 具体文件版本、物品标签、API、世界保护 |
| Ender IO | 1.12.2 目标版本待锁定 | 【❌】未验证 | 仅列入产品规划 | 具体文件版本、能源 API、NBT 和世界保护 |
| Thaumcraft 6 | 1.12.2 目标版本待锁定 | 【❌】未验证 | 仅列入产品规划 | 具体文件版本、研究/魔力接口、权限和世界保护 |
| Blood Magic | 1.12.2 目标版本待锁定 | 【❌】未验证 | 仅列入产品规划 | 具体文件版本、血能接口、容器权限和世界保护 |
| Mekanism | 1.12.2 目标版本待锁定 | 【❌】未验证 | 仅列入产品规划 | 具体文件版本、能量接口、物品状态和世界保护 |
| Astral Sorcery | 1.12.2 目标版本待锁定 | 【❌】未验证 | 仅列入产品规划 | 具体文件版本、魔力/研究接口和世界保护 |
| Botania | 1.12.2 目标版本待锁定 | 【❌】未验证 | 仅列入产品规划 | 具体文件版本、魔力网络接口和世界保护 |

状态含义：

- 【✅】已验证：记录了可复现的版本组合、验证步骤和结果。
- 【❌】未验证或不支持：禁止将其作为已支持组合对外承诺。

更新本表时必须保留 Minecraft、Java、Cleanroom/Forge、模组文件版本及哈希、客户端/服务端类型、验证日期和报告位置。


## 技术来源快照

- [Cleanroom 官方模组模板](https://github.com/CleanroomMC/CleanroomModTemplate) 的 main 分支要求 Cleanroom 0.7.0 或更高，当前配置声明 `cleanroom_version = 0.7.14-alpha`、`conventions.javaMajor = 25`，并使用 CleanroomGradle。
- [模板 wrapper 配置](https://raw.githubusercontent.com/CleanroomMC/CleanroomModTemplate/main/gradle/wrapper/gradle-wrapper.properties) 指向 Gradle 9.8.1。
- [Cleanroom 官方说明](https://github.com/CleanroomMC/Cleanroom) 将 Cleanroom 定义为 Minecraft 1.12.2 生态，并说明现代 Java 25+ 支持及官方模板入口。
- 模板配置最初于 2026-12-14 在线读取，随后克隆官方仓库并锁定上述 commit。Army build 和专用服务器启动已通过，客户端图形初始化受当前环境限制。

## 本地验证记录（2026-12-14）

- 构建命令：`GRADLE_USER_HOME=/private/tmp/army-gradle-home ./gradlew --no-daemon --no-configuration-cache -Dorg.gradle.java.installations.paths=<JDK 8 Home> build`。
- 结果：`BUILD SUCCESSFUL`。Launcher JVM 为 Azul Zulu OpenJDK 25.0.5.1，`reobfJar` 使用 Azul Zulu JDK 8.0.514。
- 默认 `runServer` 首次启动确认离线模式与 Minecraft EULA 后启动成功，加载日志包含 `Army mod initialized` 和 `Done`。开发实例 `server.properties` 为 `online-mode=false`，不得用于公开服务器。
- 2026-12-14 原型验证：`build` 成功；`runServer` 日志包含 `Registered entity army:soldier` 和 `Done`。服务端代理加载正常。控制台出现 Foundation/JLine `LinkageError`，但服务器继续完成模组加载并进入世界。尚未通过玩家客户端验证召唤、渲染或保存重载。
- 2026-12-14 P0 验证：`build` 成功，5 项 `ArmyWorldDataTest` 全部通过；`runServer` 日志包含新物品、建筑和士兵注册记录，并进入 `Done`。启动仍出现 Foundation/JLine `LinkageError`，与本次启动时一致。尚未通过玩家客户端验证放置、寻路、网络权限或世界重载。
- `runClient` 已运行至 SDL 视频初始化，随后因 `SDL_InitSubSystem failed: No available video device` 退出。崩溃报告位于忽略目录 `run/client/crash-reports/crash-2026-12-14_15.19.06-client.txt`。
- 将 `foundation.loadsall` 改为 `false` 的试验造成 Forge `SidedProxy` 注入异常，已恢复模板默认值 `true`。该试验说明不能据此判断客户端类泄漏。
