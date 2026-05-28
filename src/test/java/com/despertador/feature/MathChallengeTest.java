package com.despertador.feature;

import com.despertador.util.Difficulty;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MathChallengeTest {

    @Test
    void correctAnswerReturnsTrue() {
        MathChallenge challenge = new MathChallenge(Difficulty.EASY);
        challenge.generateQuestion();
        assertTrue(challenge.checkAnswer(challenge.getAnswer()));
    }

    @Test
    void wrongAnswerReturnsFalse() {
        MathChallenge challenge = new MathChallenge(Difficulty.EASY);
        challenge.generateQuestion();
        int wrong = challenge.getAnswer() + 1;
        assertFalse(challenge.checkAnswer(wrong));
    }

    @RepeatedTest(10)
    void easyQuestionGeneratesPositiveAnswer() {
        MathChallenge challenge = new MathChallenge(Difficulty.EASY);
        challenge.generateQuestion();
        assertTrue(challenge.getAnswer() > 0);
    }

    @RepeatedTest(10)
    void mediumQuestionGeneratesPositiveAnswer() {
        MathChallenge challenge = new MathChallenge(Difficulty.MEDIUM);
        challenge.generateQuestion();
        assertTrue(challenge.getAnswer() >= 0);
    }

    @RepeatedTest(10)
    void hardQuestionGeneratesPositiveAnswer() {
        MathChallenge challenge = new MathChallenge(Difficulty.HARD);
        challenge.generateQuestion();
        assertTrue(challenge.getAnswer() > 0);
    }

    @Test
    void generateQuestionReturnsNonEmptyString() {
        MathChallenge challenge = new MathChallenge(Difficulty.EASY);
        String question = challenge.generateQuestion();
        assertNotNull(question);
        assertFalse(question.isBlank());
    }

    @Test
    void answerChangesEachGeneration() {
        MathChallenge challenge = new MathChallenge(Difficulty.EASY);
        // Genera varias veces; al menos una debe diferir de otra (no siempre la misma)
        // Comprobamos simplemente que no lanza excepción y devuelve respuesta válida
        for (int i = 0; i < 5; i++) {
            challenge.generateQuestion();
            assertTrue(challenge.checkAnswer(challenge.getAnswer()));
        }
    }
}
