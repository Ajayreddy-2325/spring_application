package com.myshop.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class CalculatorTest {
     @Test
    void shouldAddTwoNumbers() {

        int a = 10;
        int b = 20;

        int result = a + b;

        assertEquals(30, result);
    }
}
