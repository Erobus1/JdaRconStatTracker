package io.github.erobus1;

import io.github.cdimascio.dotenv.Dotenv;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    private static BotHandler bot;
    private static Dotenv env;

    public static void main(String[] args) {
        env = Dotenv.configure()
                .ignoreIfMalformed()
                .ignoreIfMissing()
                .load();
        final String TOKEN = env.get("TOKEN");
        bot = new BotHandler(TOKEN);
    }

    public static Dotenv getEnv() {
        return env;
    }
}