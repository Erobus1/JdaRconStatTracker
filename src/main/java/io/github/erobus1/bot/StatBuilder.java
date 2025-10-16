package io.github.erobus1.bot;

import com.google.gson.JsonObject;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.MessageEmbed;

public class StatBuilder {
    public static EmbedBuilder generateEmbed(JsonObject json, MessageEmbed matchEmbed) {
        EmbedBuilder embed = new EmbedBuilder();
        JsonObject res = json.getAsJsonObject("result");

        String matchId = json.get("id").getAsString();
        embed.setFooter("Match ID: " + matchId);

        return embed;
    }
}
