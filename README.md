# ⚠️ 已迁移至新仓库：[\`jiugeyo/LSPosed-hook-hub\`](https://github.com/jiugeyo/LSPosed-hook-hub)

本仓库（goflyvpn-adblock）仅保留归档，不再维护。GoFlyVPN 去广告逻辑已迁移到 **Hook Hub**（单 APK 多应用 Hook 合集）的 1.0.0 版本：

- 新仓库：https://github.com/jiugeyo/LSPosed-hook-hub
- Hook 清单与兼容矩阵：https://github.com/jiugeyo/LSPosed-hook-hub/blob/main/HOOKS.md
- 新仓库 Release：https://github.com/jiugeyo/LSPosed-hook-hub/releases

---

# GoFlyVPN-AdBlock

LSPosed 模块：去除 GoFlyVPN（`com.ambrose.overwall`，针对 6.1.0 / versionCode 94）的广告弹窗、横幅与原生广告。

- 模块包名：`com.goflyvpn.noads`
- 入口类：`com.goflyvpn.noads.MainHook`（`assets/xposed_init`）
- 作用域：`com.ambrose.overwall`（`xposedscope` 资源已预填）
- `xposedminversion`：93（传统 `de.robv.android.xposed` API）

## Hook 列表

应用侧 `com.ambrose.overwall.ad.AdmobViewModel`：

| 方法 | 处理 |
|---|---|
| `showInterstitialAdIfAllowed(Context, String, Function0)` | 跳过广告逻辑，直接执行 `onDone` 回调（切节点 / 连接成功后的流程照常） |
| `showInterstitialAd(Context, Function0)` | 直接执行回调 |
| `loadInterstitialAd(String)` | 空操作，阻止插屏预加载 |
| `loadNativeAd(String)` | 空操作，节点列表原生广告不加载 |
| `createBannerAdView(Activity, int, String, Function1, Function1)` | 返回 null，底部横幅不创建 |

GMA SDK 兜底（`com.google.android.libraries.ads.mobile.sdk`）：

| 方法 | 处理 |
|---|---|
| `...interstitial.InterstitialAdPreloader$Companion.isAdAvailable(String)` | 返回 `false` |
| `...interstitial.InterstitialAdPreloader$Companion.start(String, PreloadConfiguration, PreloadCallback)` | 返回 `false` |
| `...banner.AdView.loadAd(BannerAdRequest, AdLoadCallback)` | 空操作 |
| `...nativead.NativeAdLoader$Companion.load(NativeAdRequest, NativeAdLoaderCallback)` | 空操作 |
| `...initialization` 对应的 `MobileAds$Companion.initialize(Context, InitializationConfig, OnAdapterInitializationCompleteListener)` | 空操作（不初始化广告 SDK） |

激励视频 `showRewardedAd` / `loadRewardedAd` 保留原样（用户手动触发，且奖励类型会以 `G-App-Reward` 上报服务端换权益）。

## 重要：与 LSPosed 2.2.2 的兼容点

LSPosed 2.2.2 的传统 API 兼容层中，`XposedHelpers.findAndHookMethod(...)` 的返回类型是 `XC_MethodHook$Unhook`（不是老版本的 `Set<Unhook>`）。`xposed-stub` 子模块里的 stub 与该签名保持一致，编译出的方法描述符才能对上；否则运行时会抛
`NoSuchMethodError: No static method findAndHookMethod(...)Ljava/util/Set;`。

## 构建

`xposed-stub` 只是编译期 stub（`compileOnly`，不会打进 APK），运行期由 LSPosed 注入真正的 `de.robv.android.xposed.*` 实现。

- 本地：`gradle :app:assembleRelease`（release 使用 debug 签名，可直接安装）
- CI：push 到 `main` 触发 `.github/workflows/build.yml`，APK 作为 artifact 上传；推送 `v*` 标签时自动创建 GitHub Release。

## 使用

1. 安装模块 APK（`app/build/outputs/apk/release/app-release.apk` 或 Actions artifact / Release）。
2. LSPosed 管理器 → 模块 → 启用「GoFlyVPN 去广告」，作用域勾选 `com.ambrose.overwall`。
3. 强制停止 GoFlyVPN 后重新打开（必要时软重启/重启）。
4. 验证：`logcat -d | grep GoFlyAdBlock` 应能看到 `loaded into ...` 和 11 条 `OK ...`。

如果 GoFlyVPN 后续升级改了 `AdmobViewModel` 的方法名/签名，改 `MainHook.java` 后重新构建即可。

## 备注

系统侧如遇 GoFlyVPN 启动即崩溃（Android 15+ 前台服务类型策略），需允许其前台服务 app-op：

```
cmd appops set com.ambrose.overwall FOREGROUND_SERVICE_SPECIAL_USE allow
```
