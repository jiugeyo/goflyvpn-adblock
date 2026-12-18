package com.goflyvpn.noads;

import android.content.Context;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * GoFlyVPN (com.ambrose.overwall) 6.1.0 去广告模块（LSPosed）。
 */
public class MainHook implements IXposedHookLoadPackage {

    private static final String TARGET_PACKAGE = "com.ambrose.overwall";
    private static final String AD_VM = "com.ambrose.overwall.ad.AdmobViewModel";
    private static final String SDK = "com.google.android.libraries.ads.mobile.sdk.";

    private static Class<?> classFor(String name, ClassLoader cl) {
        try {
            return Class.forName(name, false, cl);
        } catch (Throwable t) {
            return null;
        }
    }

    private static void hook(String clazz, ClassLoader cl, String name, Object... typesAndCb) {
        try {
            XposedHelpers.findAndHookMethod(clazz, cl, name, typesAndCb);
            XposedBridge.log("[GoFlyAdBlock] OK " + name);
        } catch (Throwable t) {
            XposedBridge.log("[GoFlyAdBlock] FAIL " + name + " : " + t);
        }
    }

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!TARGET_PACKAGE.equals(lpparam.packageName)) return;
        XposedBridge.log("[GoFlyAdBlock] loaded into " + TARGET_PACKAGE);

        ClassLoader cl = lpparam.classLoader;
        Class<?> f0 = classFor("kotlin.jvm.functions.Function0", cl);
        Class<?> f1 = classFor("kotlin.jvm.functions.Function1", cl);

        // 应用侧 AdMob 逻辑
        hook(AD_VM, cl, "showInterstitialAdIfAllowed", Context.class, String.class, f0, new AdBlockCallback(0));
        hook(AD_VM, cl, "showInterstitialAd", Context.class, f0, new AdBlockCallback(1));
        hook(AD_VM, cl, "loadInterstitialAd", String.class, new AdBlockCallback(2));
        hook(AD_VM, cl, "loadNativeAd", String.class, new AdBlockCallback(2));
        hook(AD_VM, cl, "createBannerAdView", android.app.Activity.class, int.class, String.class, f1, f1,
                new AdBlockCallback(2));

        // GMA SDK 兜底拦截
        String preloader = SDK + "interstitial.InterstitialAdPreloader$Companion";
        hook(preloader, cl, "isAdAvailable", String.class, new AdBlockCallback(3));
        hook(preloader, cl, "start", String.class,
                classFor(SDK + "common.PreloadConfiguration", cl),
                classFor(SDK + "common.PreloadCallback", cl),
                new AdBlockCallback(3));
        hook(SDK + "banner.AdView", cl, "loadAd",
                classFor(SDK + "banner.BannerAdRequest", cl),
                classFor(SDK + "common.AdLoadCallback", cl),
                new AdBlockCallback(2));
        hook(SDK + "nativead.NativeAdLoader$Companion", cl, "load",
                classFor(SDK + "nativead.NativeAdRequest", cl),
                classFor(SDK + "nativead.NativeAdLoaderCallback", cl),
                new AdBlockCallback(2));
        hook(SDK + "MobileAds$Companion", cl, "initialize",
                Context.class,
                classFor(SDK + "initialization.InitializationConfig", cl),
                classFor(SDK + "initialization.OnAdapterInitializationCompleteListener", cl),
                new AdBlockCallback(2));
    }
}
