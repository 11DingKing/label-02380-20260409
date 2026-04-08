package com.ludo.model;

import java.util.Random;

/**
 * 骰子模型
 */
public class Dice {

    private final Random random = new Random();
    private int lastValue;

    public int roll() {
        lastValue = random.nextInt(6) + 1;
        return lastValue;
    }

    public int getLastValue() {
        return lastValue;
    }
}
