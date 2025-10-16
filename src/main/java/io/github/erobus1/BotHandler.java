package io.github.erobus1;

import io.github.erobus1.listener.MessageListener;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;

public class BotHandler {
    private JDA jda;
    public BotHandler(String token) {
        JDABuilder builder = JDABuilder.createDefault(token)
                .enableIntents(GatewayIntent.GUILD_MESSAGES, GatewayIntent.MESSAGE_CONTENT)
                .addEventListeners(new MessageListener());
        builder.build();

    }

    public JDA getJda() {
        return jda;
    }
}
