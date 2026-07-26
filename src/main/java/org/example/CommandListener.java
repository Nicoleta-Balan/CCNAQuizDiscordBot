package org.example;

import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.components.buttons.Button;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CommandListener extends ListenerAdapter {

    private final List<String[]> flashcards = new ArrayList<>();

    public CommandListener() {
        try {
            File file = new File("src/main/resources/anki.txt");
            List<String> lines = Files.readAllLines(file.toPath());

            for (String line : lines) {
                if (line.startsWith("#") || line.trim().isEmpty()) continue;

                String[] parts = line.split("\t");
                if (parts.length >= 2) {
                    flashcards.add(new String[]{parts[0], parts[1]});
                }
            }
            System.out.println("✅ Loaded " + flashcards.size() + " flashcards from Anki!");
        } catch (Exception e) {
            System.out.println("❌ Failed to load flashcards!");
            e.printStackTrace();
        }
    }

    @Override
    public void onMessageReceived(@NotNull MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;

        String messageContent = event.getMessage().getContentDisplay();

        if (messageContent.equalsIgnoreCase("!quiz")) {
            if (flashcards.isEmpty()) {
                event.getChannel().sendMessage("The flashcard database is empty!").queue();
                return;
            }

            int randomIndex = new Random().nextInt(flashcards.size());
            String[] card = flashcards.get(randomIndex);

            String questionText = card[0].replace("[...]", "________");

            event.getChannel().sendMessage("**CCNA Flashcard:**\n" + questionText)
                    .addActionRow(
                            Button.primary("flashcard_" + randomIndex, "👀 Show Answer")
                    ).queue();
        }
    }

    @Override
    public void onButtonInteraction(@NotNull ButtonInteractionEvent event) {
        String buttonId = event.getComponentId();

        if (buttonId.startsWith("flashcard_")) {
            String[] parts = buttonId.split("_");
            int index = Integer.parseInt(parts[1]);

            String answerText = flashcards.get(index)[1];
            event.reply("**Answer:** " + answerText).setEphemeral(true).queue();
        }
    }
}