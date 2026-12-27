package io.github.silius124.booker.config;

import io.github.cdimascio.dotenv.Dotenv;

import java.util.Objects;

public final class Config {
    private static final Dotenv DOTENV = Dotenv.configure().ignoreIfMissing().load();
    public static final String BASE_URL = "https://restful-booker.herokuapp.com";
    public static final String USERNAME = env("BOOKER_USERNAME");
    public static final String PASSWORD = env("BOOKER_PASSWORD");

    private Config() {
    }

    private static String env(String name) {
        return Objects.requireNonNull(DOTENV.get(name), "Не задана переменная " + name + " (создай .env по .env.example)");
    }

}
