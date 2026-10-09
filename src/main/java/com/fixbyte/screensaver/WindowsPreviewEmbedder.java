package com.fixbyte.screensaver;

import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.platform.win32.WinUser;

import java.awt.Window;

public final class WindowsPreviewEmbedder {

    private final boolean embedded;
    private final WinDef.HWND parentWindow;
    private final WinDef.HWND childWindow;

    private WindowsPreviewEmbedder(boolean embedded, WinDef.HWND parentWindow, WinDef.HWND childWindow) {
        this.embedded = embedded;
        this.parentWindow = parentWindow;
        this.childWindow = childWindow;
    }

    public static WindowsPreviewEmbedder disabled() {
        return new WindowsPreviewEmbedder(false, null, null);
    }

    public static WindowsPreviewEmbedder tryEmbed(Window window, String previewHandle) {
        if (!Platform.isWindows() || window == null || previewHandle == null || previewHandle.isBlank()) {
            return disabled();
        }

        WinDef.HWND parent = parseHandle(previewHandle);
        Pointer nativeWindowPtr = Native.getComponentPointer(window);
        if (parent == null || nativeWindowPtr == null || Pointer.nativeValue(nativeWindowPtr) == 0L) {
            return disabled();
        }

        WinDef.HWND child = new WinDef.HWND(nativeWindowPtr);

        int style = User32.INSTANCE.GetWindowLong(child, WinUser.GWL_STYLE);
        style = (style | WinUser.WS_CHILD) & ~WinUser.WS_POPUP;
        User32.INSTANCE.SetWindowLong(child, WinUser.GWL_STYLE, style);

        WinDef.HWND result = User32.INSTANCE.SetParent(child, parent);
        if (result == null) {
            return disabled();
        }

        WindowsPreviewEmbedder embedder = new WindowsPreviewEmbedder(true, parent, child);
        embedder.syncBoundsIfEmbedded();
        return embedder;
    }

    public boolean isEmbedded() {
        return embedded;
    }

    public void syncBoundsIfEmbedded() {
        if (!embedded) {
            return;
        }

        WinDef.RECT rect = new WinDef.RECT();
        boolean ok = User32.INSTANCE.GetClientRect(parentWindow, rect);
        if (!ok) {
            return;
        }

        int width = Math.max(1, rect.right - rect.left);
        int height = Math.max(1, rect.bottom - rect.top);
        int flags = WinUser.SWP_NOZORDER | WinUser.SWP_NOACTIVATE | WinUser.SWP_SHOWWINDOW;
        User32.INSTANCE.SetWindowPos(childWindow, null, 0, 0, width, height, flags);
    }

    public boolean isHostAlive() {
        if (!embedded) {
            return true;
        }
        return User32.INSTANCE.IsWindow(parentWindow) && User32.INSTANCE.IsWindow(childWindow);
    }

    private static WinDef.HWND parseHandle(String raw) {
        String value = raw == null ? "" : raw.trim();
        if (value.isEmpty()) {
            return null;
        }

        try {
            long numeric;
            if (value.startsWith("0x") || value.startsWith("0X")) {
                numeric = Long.parseUnsignedLong(value.substring(2), 16);
            } else {
                numeric = Long.parseLong(value);
            }
            if (numeric == 0L) {
                return null;
            }
            return new WinDef.HWND(Pointer.createConstant(numeric));
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}

