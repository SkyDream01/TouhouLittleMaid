# Touhou Little Maid · Minecraft 26.3 NeoForge

这是 SkyDream01 维护的东方女仆非官方移植版。请在[移植版仓库](https://github.com/SkyDream01/TouhouLittleMaid)查看源码，在[移植版 Issues](https://github.com/SkyDream01/TouhouLittleMaid/issues)反馈本版本的问题。

需要 **Minecraft Java 版 26.3**、**NeoForge 26.3.0.118** 和 **Java 25**。将构建的普通 JAR 放入客户端和服务端各自的 `mods` 目录。

## 构建与测试

```powershell
.\gradlew.bat build
.\gradlew.bat runGameTestServer
.\gradlew.bat runClient
```

可安装的 JAR 位于 `build/libs`，带 `-sources` 后缀的是源码包。Linux 和 macOS 使用 `./gradlew`。

移植沿用原模组的 `touhou_little_maid` 注册命名空间。对于跨 Minecraft 大版本的旧世界，先在备份副本上测试。

## 兼容范围

本体可以独立运行。已验证客户端进入单人世界并显示默认女仆，服务端游戏测试覆盖了女仆生成、旧库存读取和流体背包的事务回滚。

上游 1.21.1 分支已改用官方 TaCZ。官方尚未发布适用于 Minecraft 26.3 的 NeoForge 版本，因此本分支未启用 TaCZ 联动。

KubeJS 和 Yes Steve Model 等旧版联动仍需单独移植。仓库带有构建所需的数据包资源，部分原有的 Gradle 数据生成器仍待更新。

## 女仆 AI 对话

AI 对话功能来自 TartaricAcid 及贡献者开发的原版东方女仆。配置模型服务后，玩家可以和女仆聊天，也可以通过对话让她切换工作或跟随状态。语音输入和朗读回复需要分别配置语音识别和语音合成服务。

对话请求发往你配置的模型服务。OpenRouter 的默认 `HTTP-Referer` 保留原项目的 GitHub 地址，用于标识应用来源。

## 来源

- 原版与 1.21.1 分支由 TartaricAcid 及贡献者维护。[TouhouLittleMaid](https://github.com/TartaricAcid/TouhouLittleMaid/tree/1.21)
- 复用了 QSZZhiYuan 的 NeoForge 26.2 社区移植。[26.2 源码](https://github.com/QSZZhiYuan/TouhouLittleMaid-26.2/tree/3ce2f52f461807cd22b4dd0c3f1233a5e19e0227)
- SDL 文件选择器迁移参考了 Huangjiang-a11y 和 Sh1roCu 的 Fabric 分支。[26.3 参考源码](https://github.com/Huangjiang-a11y/TouhouLittleMaid-Orihime-26.3/tree/c11a6b9415b511d09ead67e3e327c4419cf9e4d6)

代码按 MIT 许可使用，资源按 CC BY-NC-SA 4.0 使用。见 [LICENSE](LICENSE)。
