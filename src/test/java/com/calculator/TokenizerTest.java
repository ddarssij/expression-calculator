package com.calculator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit-тесты для токенайзера.
 */
@DisplayName("Tests for Tokenizer")
public class TokenizerTest {

    @Test
    @DisplayName("Simple expression should be tokenized correctly")
    void testSimpleTokenization() {
        List<String> tokens = Tokenizer.tokenize("2 + 3");
        assertEquals(3, tokens.size());
        assertEquals("2", tokens.get(0));
        assertEquals("+", tokens.get(1));
        assertEquals("3", tokens.get(2));
    }

    @Test
    @DisplayName("Expression with parentheses should be tokenized correctly")
    void testTokenizationWithParentheses() {
        List<String> tokens = Tokenizer.tokenize("(2 + 3) * 4");
        assertEquals(7, tokens.size());
        assertEquals("(", tokens.get(0));
        assertEquals("2", tokens.get(1));
        assertEquals("+", tokens.get(2));
        assertEquals("3", tokens.get(3));
        assertEquals(")", tokens.get(4));
        assertEquals("*", tokens.get(5));
        assertEquals("4", tokens.get(6));
    }

    @Test
    @DisplayName("Numbers should be recognized")
    void testNumberRecognition() {
        assertTrue(Tokenizer.isNumber("42"));
        assertTrue(Tokenizer.isNumber("3.14"));
        assertTrue(Tokenizer.isNumber("0"));
        assertTrue(Tokenizer.isNumber("0.0"));
        assertFalse(Tokenizer.isNumber("abc"));
    }

    @Test
    @DisplayName("Variables should be recognized")
    void testVariableRecognition() {
        assertTrue(Tokenizer.isVariable("x"));
        assertTrue(Tokenizer.isVariable("variable"));
        assertTrue(Tokenizer.isVariable("_var"));
        assertFalse(Tokenizer.isVariable("sin")); // функция, не переменная
        assertFalse(Tokenizer.isVariable("42")); // число, не переменная
    }

    @Test
    @DisplayName("Operators should be recognized")
    void testOperatorRecognition() {
        assertTrue(Tokenizer.isOperator("+"));
        assertTrue(Tokenizer.isOperator("-"));
        assertTrue(Tokenizer.isOperator("*"));
        assertTrue(Tokenizer.isOperator("/"));
        assertTrue(Tokenizer.isOperator("^"));
        assertFalse(Tokenizer.isOperator("2"));
    }

    @Test
    @DisplayName("Parentheses should be recognized")
    void testParenthesesRecognition() {
        assertTrue(Tokenizer.isOpenParen("("));
        assertFalse(Tokenizer.isOpenParen(")"));
        assertTrue(Tokenizer.isCloseParen(")"));
        assertFalse(Tokenizer.isCloseParen("("));
    }

    @Test
    @DisplayName("Expression with function should be tokenized correctly")
    void testTokenizationWithFunction() {
        List<String> tokens = Tokenizer.tokenize("sin(3.14)");
        assertEquals(4, tokens.size());
        assertEquals("sin", tokens.get(0));
        assertEquals("(", tokens.get(1));
        assertEquals("3.14", tokens.get(2));
        assertEquals(")", tokens.get(3));
    }

    @Test
    @DisplayName("Whitespace should be ignored")
    void testWhitespaceIgnored() {
        List<String> tokens1 = Tokenizer.tokenize("2 + 3");
        List<String> tokens2 = Tokenizer.tokenize("2+3");
        List<String> tokens3 = Tokenizer.tokenize("2  +  3");
        
        assertEquals(tokens1.size(), tokens2.size());
        assertEquals(tokens2.size(), tokens3.size());
    }

    @Test
    @DisplayName("Complex expression should be tokenized correctly")
    void testComplexTokenization() {
        List<String> tokens = Tokenizer.tokenize("(a + b) * sin(x) / 2");
        
        assertFalse(tokens.isEmpty());
        assertTrue(tokens.contains("("));
        assertTrue(tokens.contains(")"));
        assertTrue(tokens.contains("a"));
        assertTrue(tokens.contains("b"));
        assertTrue(tokens.contains("sin"));
        assertTrue(tokens.contains("x"));
        assertTrue(tokens.contains("2"));
    }

    @Test
    @DisplayName("Negative numbers should be tokenized correctly")
    void testNegativeNumbers() {
        List<String> tokens = Tokenizer.tokenize("-5 + 3");
        assertTrue(tokens.contains("-"));
        assertTrue(tokens.contains("5"));
        assertTrue(tokens.contains("3"));
    }

    @Test
    @DisplayName("Power operator should be recognized")
    void testPowerOperator() {
        List<String> tokens = Tokenizer.tokenize("2 ^ 3");
        assertEquals(3, tokens.size());
        assertEquals("^", tokens.get(1));
    }
}
