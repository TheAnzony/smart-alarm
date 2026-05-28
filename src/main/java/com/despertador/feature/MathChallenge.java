package com.despertador.feature;

import com.despertador.util.Difficulty;

import java.util.Random;

/**
 * Reto matemático que debe resolverse para apagar la alarma.
 * Impide la detención hasta que el usuario introduce la respuesta correcta.
 */
public class MathChallenge {

    private final Difficulty difficulty;
    private int answer;
    private String question;
    private final Random random = new Random();

    public MathChallenge(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    /**
     * Genera una operación matemática acorde a la dificultad y devuelve el enunciado.
     * Guarda la respuesta internamente para validarla después.
     */
    public String generateQuestion() {
        return switch (difficulty) {
            case EASY   -> generateEasy();
            case MEDIUM -> generateMedium();
            case HARD   -> generateHard();
        };
    }

    private String generateEasy() {
        int a = random.nextInt(10) + 1;
        int b = random.nextInt(10) + 1;
        answer = a + b;
        question = a + " + " + b + " = ?";
        return question;
    }

    private String generateMedium() {
        int a = random.nextInt(20) + 10;
        int b = random.nextInt(20) + 10;
        // Siempre multiplicación o resta sin negativos
        if (random.nextBoolean()) {
            answer = a * b;
            question = a + " × " + b + " = ?";
        } else {
            int max = Math.max(a, b);
            int min = Math.min(a, b);
            answer = max - min;
            question = max + " - " + min + " = ?";
        }
        return question;
    }

    private String generateHard() {
        int a = random.nextInt(50) + 20;
        int b = random.nextInt(30) + 10;
        int c = random.nextInt(10) + 1;
        answer = a * b + c;
        question = "(" + a + " × " + b + ") + " + c + " = ?";
        return question;
    }

    public boolean checkAnswer(int userAnswer) {
        return userAnswer == answer;
    }

    public Difficulty getDifficulty() { return difficulty; }

    public int getAnswer() { return answer; }
}
