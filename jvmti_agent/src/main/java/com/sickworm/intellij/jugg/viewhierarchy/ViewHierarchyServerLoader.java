package com.sickworm.intellij.jugg.viewhierarchy;

import android.content.Context;

/** Compatibility entry: local-only builds never start device inspection. */
public final class ViewHierarchyServerLoader {
    private ViewHierarchyServerLoader() {}
    public static void init(Context context) {}
}
