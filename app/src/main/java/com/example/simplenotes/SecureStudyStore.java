
package com.example.simplenotes;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class SecureStudyStore {

    private static final String ALIAS = "studylock_aes_key";
    private static final String PREFS = "secure_study_data";

    private static SecretKey getKey() throws Exception {

        KeyStore store =
                KeyStore.getInstance("AndroidKeyStore");
        store.load(null);

        SecretKey key = (SecretKey)
                store.getKey(ALIAS, null);

        if (key != null) return key;

        KeyGenerator generator =
                KeyGenerator.getInstance(
                        KeyProperties.KEY_ALGORITHM_AES,
                        "AndroidKeyStore"
                );

        KeyGenParameterSpec spec =
                new KeyGenParameterSpec.Builder(
                        ALIAS,
                        KeyProperties.PURPOSE_ENCRYPT |
                                KeyProperties.PURPOSE_DECRYPT
                )
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(
                                KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setKeySize(256)
                        .build();

        generator.init(spec);
        return generator.generateKey();
    }

    private static String encrypt(String plain)
            throws Exception {

        Cipher cipher =
                Cipher.getInstance("AES/GCM/NoPadding");

        cipher.init(Cipher.ENCRYPT_MODE, getKey());

        byte[] iv = cipher.getIV();
        byte[] encrypted = cipher.doFinal(
                plain.getBytes(StandardCharsets.UTF_8));

        byte[] combined =
                new byte[iv.length + encrypted.length];

        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(encrypted, 0, combined,
                iv.length, encrypted.length);

        return Base64.encodeToString(
                combined, Base64.NO_WRAP);
    }

    private static String decrypt(String stored)
            throws Exception {

        byte[] combined =
                Base64.decode(stored, Base64.NO_WRAP);

        if (combined.length < 29) {
            throw new SecurityException("Invalid encrypted data");
        }

        byte[] iv = new byte[12];
        byte[] encrypted =
                new byte[combined.length - 12];

        System.arraycopy(combined, 0, iv, 0, 12);
        System.arraycopy(combined, 12, encrypted,
                0, encrypted.length);

        Cipher cipher =
                Cipher.getInstance("AES/GCM/NoPadding");

        cipher.init(
                Cipher.DECRYPT_MODE,
                getKey(),
                new GCMParameterSpec(128, iv)
        );

        return new String(
                cipher.doFinal(encrypted),
                StandardCharsets.UTF_8);
    }

    public static void save(Context context,
                            String subject,
                            int start,
                            int end) throws Exception {

        JSONObject data = new JSONObject();

        data.put("subject", subject);
        data.put("start", start);
        data.put("end", end);

        String encrypted = encrypt(data.toString());

        SharedPreferences prefs =
                context.getSharedPreferences(
                        PREFS, Context.MODE_PRIVATE);

        boolean saved = prefs.edit()
                .putString("schedule", encrypted)
                .commit();

        if (!saved) {
            throw new Exception("Unable to save schedule");
        }
    }

    public static Schedule load(Context context)
            throws Exception {

        SharedPreferences prefs =
                context.getSharedPreferences(
                        PREFS, Context.MODE_PRIVATE);

        String stored =
                prefs.getString("schedule", null);

        if (stored == null) return null;

        JSONObject data =
                new JSONObject(decrypt(stored));

        return new Schedule(
                data.getString("subject"),
                data.getInt("start"),
                data.getInt("end")
        );
    }

    public static class Schedule {

        public final String subject;
        public final int start;
        public final int end;

        Schedule(String subject, int start, int end) {
            this.subject = subject;
            this.start = start;
            this.end = end;
        }
    }
}
