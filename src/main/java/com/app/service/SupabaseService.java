package com.app.service;

import com.app.model.Task;
import com.app.util.AppConfig;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.*;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.List;

/**
 * Thin wrapper around Supabase REST + Auth APIs.
 * All credentials come from AppConfig (loaded from .env).
 */
public class SupabaseService {

    // ── Singleton ──────────────────────────────────────
    private static SupabaseService instance;
    public static SupabaseService getInstance() {
        if (instance == null) instance = new SupabaseService();
        return instance;
    }

    private final HttpClient http;
    private final Gson gson = new GsonBuilder().create();
    private String accessToken;   // set after login — used for RLS

    private SupabaseService() {
        http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    // ── Helpers ────────────────────────────────────────

    private String baseUrl()   { return AppConfig.getSupabaseUrl(); }
    private String anonKey()   { return AppConfig.getAnonKey(); }

    private HttpRequest.Builder authBuilder(String url) {
        var b = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type",  "application/json")
                .header("apikey",        anonKey())
                .header("Prefer",        "return=representation");
        if (accessToken != null) {
            b.header("Authorization", "Bearer " + accessToken);
        } else {
            b.header("Authorization", "Bearer " + anonKey());
        }
        return b;
    }

    private String send(HttpRequest req) throws IOException, InterruptedException {
        HttpResponse<String> res = http.send(req, BodyHandlers.ofString());
        if (res.statusCode() >= 400) {
            throw new IOException("HTTP " + res.statusCode() + ": " + res.body());
        }
        return res.body();
    }

    // ── Auth ───────────────────────────────────────────

    /**
     * Sign in with email + password via Supabase Auth.
     * @return true on success, false on bad credentials.
     */
    public boolean signIn(String email, String password) throws IOException, InterruptedException {
        String url  = baseUrl() + "/auth/v1/token?grant_type=password";
        String body = gson.toJson(new LoginPayload(email, password));

        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/json")
                .header("apikey", anonKey())
                .POST(BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> res = http.send(req, BodyHandlers.ofString());
        System.out.println("Supabase response: " + res.statusCode() + " " + res.body());
        if (res.statusCode() == 200) {
            JsonObject json = JsonParser.parseString(res.body()).getAsJsonObject();
            accessToken = json.get("access_token").getAsString();
            return true;
        }
        return false;
    }

    /** Sign out — clears the local access token. */
    public void signOut() {
        accessToken = null;
    }

    /** Returns true if a session is active. */
    public boolean isLoggedIn() {
        return accessToken != null;
    }

    // ── Tasks CRUD ─────────────────────────────────────

    public List<Task> fetchTasks() throws IOException, InterruptedException {
        String url = baseUrl() + "/rest/v1/tasks?select=*&order=created_at.desc";
        HttpRequest req = authBuilder(url).GET().build();
        String json = send(req);
        Type listType = new TypeToken<List<Task>>(){}.getType();
        return gson.fromJson(json, listType);
    }

    public Task createTask(Task task) throws IOException, InterruptedException {
        String url  = baseUrl() + "/rest/v1/tasks";
        String body = gson.toJson(task);
        HttpRequest req = authBuilder(url)
                .POST(BodyPublishers.ofString(body))
                .build();
        String json = send(req);
        Task[] arr = gson.fromJson(json, Task[].class);
        return arr.length > 0 ? arr[0] : task;
    }

    public void updateCompleted(int id, boolean completed) throws IOException, InterruptedException {
        String url  = baseUrl() + "/rest/v1/tasks?id=eq." + id;
        String body = "{\"completed\":" + completed + "}";
        HttpRequest req = authBuilder(url)
                .method("PATCH", BodyPublishers.ofString(body))
                .build();
        send(req);
    }

    public void deleteTask(int id) throws IOException, InterruptedException {
        String url = baseUrl() + "/rest/v1/tasks?id=eq." + id;
        HttpRequest req = authBuilder(url).DELETE().build();
        send(req);
    }

    // ── Inner payload class ────────────────────────────

    private static class LoginPayload {
        final String email, password;
        LoginPayload(String e, String p) { email = e; password = p; }
    }
}
