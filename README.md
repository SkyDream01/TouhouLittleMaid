# Touhou Little Maid · Minecraft 26.3 NeoForge

这是东方女仆的非官方移植分支。需要 **Minecraft Java 版 26.3**、**NeoForge 26.3.0.118** 和 **Java 25**。将构建的普通 JAR 放入客户端和服务端各自的 `mods` 目录。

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

TaCZ、KubeJS 和 Yes Steve Model 等旧版联动仍需单独移植。仓库带有构建所需的数据包资源，部分原有的 Gradle 数据生成器仍待更新。

## 来源

- 原版与 1.21.1 分支由 TartaricAcid 及贡献者维护。[TouhouLittleMaid](https://github.com/TartaricAcid/TouhouLittleMaid/tree/1.21)
- 复用了 QSZZhiYuan 的 NeoForge 26.2 社区移植。[26.2 源码](https://github.com/QSZZhiYuan/TouhouLittleMaid-26.2/tree/3ce2f52f461807cd22b4dd0c3f1233a5e19e0227)
- SDL 文件选择器迁移参考了 Huangjiang-a11y 和 Sh1roCu 的 Fabric 分支。[26.3 参考源码](https://github.com/Huangjiang-a11y/TouhouLittleMaid-Orihime-26.3/tree/c11a6b9415b511d09ead67e3e327c4419cf9e4d6)

代码按 MIT 许可使用，资源按 CC BY-NC-SA 4.0 使用。见 [LICENSE](LICENSE)。
