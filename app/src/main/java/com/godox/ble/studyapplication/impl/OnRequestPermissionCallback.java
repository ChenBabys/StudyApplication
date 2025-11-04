package com.godox.ble.studyapplication.impl;

import androidx.annotation.NonNull;

import java.util.List;

public interface OnRequestPermissionCallback {
    void onGranted(@NonNull List<String> agreeList, boolean isAllAgree);

    default void onDenied(@NonNull List<String> permissions, boolean doNotAskAgain) {
    }
}
