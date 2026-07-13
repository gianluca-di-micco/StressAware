package it.uniba.stressaware.service;

import java.io.IOException;

public class TextToSpeechService {

    public static void speak(String text) {

        if (text == null || text.isBlank()) {
            return;
        }

        try {

            String command =
                    "Add-Type -AssemblyName System.Speech;" +
                            "$speaker = New-Object System.Speech.Synthesis.SpeechSynthesizer;" +
                            "$speaker.Speak('" +
                            text.replace("'", " ") +
                            "');";

            new ProcessBuilder(
                    "powershell",
                    "-Command",
                    command
            ).start();

        } catch (IOException e) {

            System.out.println("Errore TTS: " + e.getMessage());

        }

    }

}