package com.ludo.model;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DiceTest {

    @RepeatedTest(100)
    void roll_shouldReturnValueBetween1And6() {
        Dice dice = new Dice();
        int value = dice.roll();
        assertThat(value).isBetween(1, 6);
    }

    @Test
    void getLastValue_shouldReturnLastRolledValue() {
        Dice dice = new Dice();
        int value = dice.roll();
        assertThat(dice.getLastValue()).isEqualTo(value);
    }

    @RepeatedTest(50)
    void roll_shouldProduceVariedResults() {
        Dice dice = new Dice();
        boolean[] seen = new boolean[7];
        for (int i = 0; i < 1000; i++) {
            seen[dice.roll()] = true;
        }
        // 1000次掷骰应该能覆盖所有值
        for (int i = 1; i <= 6; i++) {
            assertThat(seen[i]).as("应该掷出过 " + i).isTrue();
        }
    }
}
