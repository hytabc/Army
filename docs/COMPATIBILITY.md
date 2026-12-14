# 兼容性矩阵

此矩阵只记录实际验证状态。产品设计目标不代表已经兼容。

| 目标 | 版本/环境 | 状态 | 已验证内容 | 待验证内容 |
| --- | --- | --- | --- | --- |
| 主机 Java | Azul Zulu OpenJDK 25.0.5.1，macOS arm64 | 【✅】已检测 | `java -version`、`javac -version`；本机 Gradle 8.14.4 可在临时 Gradle 用户目录下启动并报告 Java 25 | Cleanroom、Minecraft 和模组构建/运行 |
| Cleanroom | Minecraft 1.12.2；模板当前配置 Cleanroom 0.7.14-alpha、Java major 25、CleanroomGradle settings plugin 0.22.0、Gradle 9.8.1 | 【❌】未验证 | 已在线检查官方模板配置和 Cleanroom 运行时说明 | 本地取得模板、Gradle 9.8.1/插件依赖解析、构建、客户端和专用服务器启动 |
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
- 以上是 2026-12-14 在线读取的模板配置快照。Army 尚未下载模板或解析依赖，兼容矩阵仍为【❌】未验证。模板 main 后续变化时，以实际检出的 commit 为准。
