package com.example.medicinereminder.api;

import android.content.Context;
import android.content.Intent;

import com.example.medicinereminder.LoginActivity;
import com.example.medicinereminder.SessionManager;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * ApiClient.java — Retrofit singleton setup
 *
 * BASE URL: http://10.0.2.2:3000/
 * → 10.0.2.2 is the special Android emulator address for localhost on your Mac.
 * → PORT 3000 matches backend/.env PORT=3000
 *
 * OkHttp Interceptor:
 *  - Attaches "Authorization: Bearer <token>" to every request.
 *  - If any response returns 401 (token expired/invalid), auto-clears the
 *    session and redirects the user to the Login screen.
 */
public class ApiClient {

    // 10.0.2.2 is the special Android emulator address for localhost on your Mac
    // PORT 3000 matches backend/.env PORT=3000
    private static final String BASE_URL = "http://10.0.2.2:3000/";

    /**
     * Creates and returns a Retrofit instance.
     *
     * @param sessionManager - used to retrieve and clear the stored JWT token
     * @param context        - used for auto-redirect to LoginActivity on 401
     */
    public static Retrofit getClient(SessionManager sessionManager, Context context) {

        OkHttpClient client = new OkHttpClient.Builder()

                // ── Auth interceptor: attach Bearer token + handle 401 ──────────────
                .addInterceptor(chain -> {
                    Request original = chain.request();

                    Request.Builder requestBuilder = original.newBuilder()
                            .header("Content-Type", "application/json");

                    // Attach token if available
                    String token = sessionManager.getToken();
                    if (token != null && !token.isEmpty()) {
                        requestBuilder.header("Authorization", "Bearer " + token);
                    }

                    Response response = chain.proceed(requestBuilder.build());

                    // 401 = token expired or invalid → auto-logout + go to Login
                    if (response.code() == 401 && context != null) {
                        sessionManager.logout();
                        Intent intent = new Intent(context, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        context.startActivity(intent);
                    }

                    return response;
                })
                .build();

        return new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    /**
     * Overload without context — for places that don't need auto-redirect on 401.
     * (Backward-compatible; use the two-arg version where possible.)
     */
    public static Retrofit getClient(SessionManager sessionManager) {
        return getClient(sessionManager, null);
    }
}
