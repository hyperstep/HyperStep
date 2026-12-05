/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin；依据 Apache License 2.0 修改并重新分发。
 */
package io.github.mm98573.hyperstep.config

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Also synchronizes changes made from Android's per-app language settings. */
class LanguageChangedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_LOCALE_CHANGED) AppLanguage.notifyChanged(context)
    }
}
