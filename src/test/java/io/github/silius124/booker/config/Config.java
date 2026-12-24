package io.github.silius124.booker.config;

import io.github.cdimascio.dotenv.Dotenv;

public final class Config {
    public static final String BASE_URL = "https://restful-booker.herokuapp.com";
    public static final String USERNAME = env("BOOKER_USERNAME");
    public static final String PASSWORD = env("BOOKER_PASSWORD");

    private Config() {
    }

    private static String env(String name) {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        return dotenv.get(name);
    }

}
