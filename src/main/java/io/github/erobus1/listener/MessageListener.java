package io.github.erobus1.listener;

import com.google.gson.JsonObject;
import io.github.erobus1.Main;
import io.github.erobus1.bot.StatBuilder;
import io.github.erobus1.web.WebHelper;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;
import org.slf4j.LoggerFactory;
import org.slf4j.MarkerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MessageListener extends ListenerAdapter {
    @Override
    public void onMessageReceived(@NotNull MessageReceivedEvent event) {
        if (!event.isFromGuild() || event.getAuthor().isBot()) return;
        if (event.getMessage().getContentRaw().equalsIgnoreCase("=test") && event.getAuthor().getId().equals(Main.getEnv().get("DEV"))) {
            LoggerFactory.getLogger(MessageListener.class).info("Test Start");
            return;
        }

        TextChannel skrimChannel;
        String content = event.getMessage().getContentRaw();
        final String CATEGORY = Main.getEnv().get("CATEGORY");
        final Pattern PATTERN = Pattern.compile("https?:\\/\\/[a-zA-Z0-9\\.]+(:[0-9]+)?\\/games\\/[0-9]+");

        Matcher matcher = PATTERN.matcher(content);
        if (!matcher.find()) return;

        String contentUrl = matcher.group();
        String targetUrl = contentUrl.replaceFirst("games\\/", "api/get_map_scoreboard?map_id=");
        Pattern idPattern = Pattern.compile("[0-9]+$");
        Matcher idMatcher = idPattern.matcher(contentUrl);
        idMatcher.find();
        String matchId = idMatcher.group();



        if (event.isFromThread()) {
            skrimChannel = event.getGuildChannel().asThreadChannel().getParentMessageChannel().asTextChannel();
        } else {
            skrimChannel = event.getGuildChannel().asTextChannel();
        }

        if (skrimChannel.getParentCategoryId() == null || !skrimChannel.getParentCategoryId().equals(CATEGORY)) return;
        //System.out.println("[MessageListener] " + event.getMessage().getContentRaw());
        JsonObject json;
        try {
            json = WebHelper.getJsonFromUrl(targetUrl);
            //System.out.println(new GsonBuilder().setPrettyPrinting().create().toJson(json));
        } catch (RuntimeException e) {
            //Error Handling
            System.out.println("Gab nen fehler GRR");
            return;
        }
        if (json.get("failed").getAsBoolean()) {
            //Error Handling: Falsche Map (Spiel) ID
            return;
        }

        final String TARGET_CHANNEL_ID = Main.getEnv().get("TARGET");
        TextChannel ch = event.getGuild().getTextChannelById(TARGET_CHANNEL_ID);
        if (ch == null) return;

        List<Message> bots = new ArrayList<>(10);
        ch.getIterableHistory()
                .cache(false)
                .forEachAsync(m -> {
                    if (m.getAuthor().isBot() && m.getAuthor().getId().equals(event.getJDA().getSelfUser().getId())) bots.add(m);
                    return bots.size() < 10;       // stoppt, sobald 10 gesammelt
                })
                .thenRun(() -> {
                    boolean postet = bots.stream().anyMatch(m ->
                            m.getEmbeds().stream().anyMatch(embed ->
                                    embed.getFooter().getText().equals("Match ID: " + matchId)));

                    if (!postet) {
                        skrimChannel.getHistoryFromBeginning(3).queue(h -> {
                            Message botMessage = h.getRetrievedHistory().stream().filter(m -> m.getAuthor().isBot()).findFirst().get();
                            MessageEmbed matchEmbed = botMessage.getEmbeds().get(0);
                            EmbedBuilder embed = StatBuilder.generateEmbed(json, matchEmbed);
                            ch.sendMessageEmbeds(embed.build()).queue();
                        });

                    }
                });
    }
}
