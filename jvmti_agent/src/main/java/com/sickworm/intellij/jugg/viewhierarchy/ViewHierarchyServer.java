package com.sickworm.intellij.jugg.viewhierarchy;
import android.content.Context;
/** Local-only agent exposes no device inspection socket. */
public final class ViewHierarchyServer {
    private ViewHierarchyServer() {}
    public static synchronized boolean start(Context context) { return false; }
}
