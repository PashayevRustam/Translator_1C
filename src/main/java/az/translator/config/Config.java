package az.translator.config;

public class Config {

    private Config() {
    }

    public static final String API_KEY =
            "";

    public static final String API_URL =
            "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions";

    public static final String MODEL =
            "gemini-3.5-flash-lite";

    public static final int BATCH_SIZE = 40;

}