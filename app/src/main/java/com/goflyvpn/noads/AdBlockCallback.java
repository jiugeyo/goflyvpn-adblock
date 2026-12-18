package com.goflyvpn.noads;

import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XposedHelpers;

/**
 * mode 0: 直接调用 param.args[2].invoke()
 * mode 1: 直接调用 param.args[1].invoke()
 * mode 2: 直接返回 null（空操作）
 * mode 3: 返回 Boolean.FALSE
 */
public class AdBlockCallback extends XC_MethodReplacement {
    private final int mode;

    public AdBlockCallback(int mode) {
        this.mode = mode;
    }

    @Override
    protected Object replaceHookedMethod(MethodHookParam param) throws Throwable {
        if (mode == 2) return null;
        if (mode == 3) return Boolean.FALSE;
        Object cb = param.args[mode == 0 ? 2 : 1];
        if (cb == null) return null;
        XposedHelpers.callMethod(cb, "invoke");
        return null;
    }
}
