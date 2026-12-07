package com.app.chatapp.core.utils;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.util.Base64;
import android.util.Log;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class DebugUtils {
    public static void logPackageSignature(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(
                    context.getPackageName(),
                    PackageManager.GET_SIGNATURES);
            for (Signature signature : info.signatures) {
                MessageDigest md = MessageDigest.getInstance("SHA");
                md.update(signature.toByteArray());
                String hash = Base64.encodeToString(md.digest(), Base64.DEFAULT);
                Log.d("DebugUtils", "Package Signature (SHA-1): " + hash);
                
                // Hex format often used in Firebase
                StringBuilder hexString = new StringBuilder();
                byte[] digest = md.digest();
                for (byte b : digest) {
                    hexString.append(String.format("%02X:", b));
                }
                if (hexString.length() > 0) hexString.setLength(hexString.length() - 1);
                Log.d("DebugUtils", "Package Signature (HEX): " + hexString.toString());
            }
        } catch (Exception e) {
            Log.e("DebugUtils", "Error getting signature", e);
        }
    }
}
