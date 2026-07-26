package org.example;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.components.buttons.Button;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Random;

public class CommandListener extends ListenerAdapter {

    @Override
    public void onMessageReceived(@NotNull MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;

        String messageContent = event.getMessage().getContentDisplay();

        if (messageContent.equalsIgnoreCase("!ping")) {
            event.getChannel().sendMessage("Pong! Active connection.").queue();
        }

        if (messageContent.equalsIgnoreCase("!quiz")) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                File jsonFile = new File("src/main/resources/questions.json");
                JsonNode questionsArray = mapper.readTree(jsonFile);

                // 2. Pick a random question
                int randomIndex = new Random().nextInt(questionsArray.size());
                JsonNode randomQuestion = questionsArray.get(randomIndex);

                // 3. Extract text and correct answer
                String questionText = randomQuestion.get("text").asText();
                String correctAnswer = randomQuestion.get("correct").asText();

                // 4. Send the message with buttons, embedding the correct answer in the ID
                event.getChannel().sendMessage(questionText)
                        .addActionRow(
                                Button.primary("ans_A_" + correctAnswer, "A"),
                                Button.primary("ans_B_" + correctAnswer, "B"),
                                Button.primary("ans_C_" + correctAnswer, "C"),
                                Button.primary("ans_D_" + correctAnswer, "D")
                        ).queue();

            } catch (Exception e) {
                event.getChannel().sendMessage("An error occurred while reading the database!").queue();
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onButtonInteraction(@NotNull ButtonInteractionEvent event) {
        String buttonId = event.getComponentId();

        if (buttonId.startsWith("ans_")) {
            // Split the ID into parts: ["ans", "pressedLetter", "correctLetter"]
            String[] parts = buttonId.split("_");
            String pressedLetter = parts[1];
            String correctLetter = parts[2];

            // Check if the answer is correct
            if (pressedLetter.equals(correctLetter)) {
                event.reply("✅ **Correct!**").queue();
            } else {
                event.reply("❌ **Incorrect!** The correct answer was **" + correctLetter + "**.").queue();
            }
        }
    }
}