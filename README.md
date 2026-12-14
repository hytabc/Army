# Army

Minecraft Java Edition 1.12.2 的微型自主军团 mod。产品需求见 [`docs/PRD_微型自主军团.md`](docs/PRD_微型自主军团.md)，分阶段研发计划见 [`plans/DEVELOPMENT_PLAN.md`](plans/DEVELOPMENT_PLAN.md)。

## 当前状态

项目处于 P0 技术验证阶段。目标运行时为 Java 25，优先验证 Cleanroom。只有通过运行时、专用服务器、存档和世界保护验证后，才开始大规模游戏逻辑实现。

## 推送到 GitHub

在网络可访问 GitHub 且本机 Git 凭据已配置后，从仓库目录运行：

```sh
./scripts/push.sh
```

脚本推送当前分支并设置上游分支，不会自动创建提交，也不会强制覆盖远端历史。需要先提交本地改动。
