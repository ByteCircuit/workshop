package com.app.util;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.cdimascio.dotenv.DotenvException;

/**
 * Loads Supabase credentials from a .env file.
 * Credentials are NEVER hardcoded — always read at runtime.
 */
public class AppConfig {

    private static final Dotenv dotenv;

    static {
        try {
            dotenv = Dotenv.configure()
                    .directory(".")          // look in the working directory
                    .ignoreIfMissing()       // won't crash if .env is absent
                    .load();
        } catch (DotenvException e) {
            throw new RuntimeException("Failed to load .env file: " + e.getMessage(), e);
        }
    }

    public static String getSupabaseUrl() {
        String val = dotenv.get("SUPABASE_URL", "");
        if (val.isBlank()) throw new RuntimeException("SUPABASE_URL is not set in .env");
        return val;
    }

    public static String getAnonKey() {
        String val = dotenv.get("SUPABASE_ANON_KEY", "");
        if (val.isBlank()) throw new RuntimeException("SUPABASE_ANON_KEY is not set in .env");
        return val;
    }
}
