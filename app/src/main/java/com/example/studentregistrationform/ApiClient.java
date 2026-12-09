
package com.example.studentregistrationform;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ApiClient {

    // Special address for accessing the laptop
    // from the Android emulator.
    private static final String BASE_URL =
            "http://10.50.0.218:3000";

    private static final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private static final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    public interface Callback {
        void onResult(boolean success, String message);
    }

    // POST: Send student details to the server
    public static void registerStudent(
            String name,
            String regNumber,
            String email,
            Callback callback) {

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(
                        BASE_URL + "/api/students"
                );

                connection = (HttpURLConnection)
                        url.openConnection();

                connection.setRequestMethod("POST");
                connection.setRequestProperty(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                );

                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setDoOutput(true);

                JSONObject student = new JSONObject();

                student.put("studentName", name);
                student.put("registrationNumber", regNumber);
                student.put("email", email);

                byte[] data = student.toString()
                        .getBytes(StandardCharsets.UTF_8);

                try (OutputStream output =
                             connection.getOutputStream()) {
                    output.write(data);
                }

                int responseCode =
                        connection.getResponseCode();

                InputStream input;

                if (responseCode >= 200 &&
                        responseCode < 300) {
                    input = connection.getInputStream();
                } else {
                    input = connection.getErrorStream();
                }

                StringBuilder response =
                        new StringBuilder();

                if (input != null) {
                    try (BufferedReader reader =
                                 new BufferedReader(
                                         new InputStreamReader(input))) {

                        String line;

                        while ((line = reader.readLine()) != null) {
                            response.append(line);
                        }
                    }
                }

                JSONObject result =
                        new JSONObject(response.toString());

                boolean success =
                        responseCode >= 200 &&
                                responseCode < 300;

                String message = result.optString(
                        "message",
                        "Server response received"
                );

                mainHandler.post(() ->
                        callback.onResult(success, message)
                );

            } catch (Exception e) {

                String error = e.getMessage();

                mainHandler.post(() ->
                        callback.onResult(
                                false,
                                "Connection failed: " + error
                        )
                );

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }
}
