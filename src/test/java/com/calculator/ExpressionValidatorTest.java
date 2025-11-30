package com.calculator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit-тесты для валидатора выражений.
 */
@DisplayName("Tests for ExpressionValidator")
public class ExpressionValidatorTest {

    @Test
    @DisplayName("Valid simple expression should pass validation")
    void testValidSimpleExpression() {
        List<String> tokens = Tokenizer.tokenize("2 + 2");
        ExpressionValidator.ValidationResult result = ExpressionValidator.validate(tokens);
        assertTrue(result.isValid);
    }

    @Test
    @DisplayName("Empty expression should fail validation")
    void testEmptyExpression() {
        ExpressionValidator.ValidationResult result = ExpressionValidator.validate(List.of());
        assertFalse(result.isValid);
    }

    @Test
    @DisplayName("Unmatched opening bracket should fail")
    void testUnmatchedOpenBracket() {
        List<String> tokens = Tokenizer.tokenize("2 + (3");
        ExpressionValidator.ValidationResult result = ExpressionValidator.validate(tokens);
        assertFalse(result.isValid);
    }

    @Test
    @DisplayName("Unmatched closing bracket should fail")
    void testUnmatchedCloseBracket() {
        List<String> tokens = Tokenizer.tokenize("2 + 3)");
        ExpressionValidator.ValidationResult result = ExpressionValidator.validate(tokens);
        assertFalse(result.isValid);
    }

    @Test
    @DisplayName("Double plus operators should pass (unary plus after operator)")
    void testDoubleOperators() {
        List<String> tokens = Tokenizer.tokenize("2 + + 3");
        ExpressionValidator.ValidationResult result = ExpressionValidator.validate(tokens);
        assertTrue(result.isValid); // unary plus is now allowed
    }

    @Test
    @DisplayName("Empty parentheses should fail validation")
    void testEmptyParentheses() {
        List<String> tokens = Tokenizer.tokenize("2 + ()");
        ExpressionValidator.ValidationResult result = ExpressionValidator.validate(tokens);
        assertFalse(result.isValid);
    }

    @Test
    @DisplayName("Function without parentheses should fail")
    void testFunctionWithoutParentheses() {
        List<String> tokens = Tokenizer.tokenize("sin + 2");
        ExpressionValidator.ValidationResult result = ExpressionValidator.validate(tokens);
        assertFalse(result.isValid);
    }

    @Test
    @DisplayName("Valid function expression should pass")
    void testValidFunctionExpression() {
        List<String> tokens = Tokenizer.tokenize("sin(0)");
        ExpressionValidator.ValidationResult result = ExpressionValidator.validate(tokens);
        assertTrue(result.isValid);
    }

    @Test
    @DisplayName("Operator at start should fail")
    void testOperatorAtStart() {
        List<String> tokens = Tokenizer.tokenize("* 2 + 3");
        ExpressionValidator.ValidationResult result = ExpressionValidator.validate(tokens);
        assertFalse(result.isValid);
    }

    @Test
    @DisplayName("Operator at end should fail")
    void testOperatorAtEnd() {
        List<String> tokens = Tokenizer.tokenize("2 + 3 *");
        ExpressionValidator.ValidationResult result = ExpressionValidator.validate(tokens);
        assertFalse(result.isValid);
    }

    @Test
    @DisplayName("Valid complex expression should pass")
    void testValidComplexExpression() {
        List<String> tokens = Tokenizer.tokenize("(2 + 3) * sin(x) / 4");
        ExpressionValidator.ValidationResult result = ExpressionValidator.validate(tokens);
        assertTrue(result.isValid);
    }

    @Test
    @DisplayName("Variables should be extracted correctly")
    void testGetVariables() {
        List<String> tokens = Tokenizer.tokenize("a + b * c");
        var variables = ExpressionValidator.getVariables(tokens);
        
        assertEquals(3, variables.size());
        assertTrue(variables.contains("a"));
        assertTrue(variables.contains("b"));
        assertTrue(variables.contains("c"));
    }

    @Test
    @DisplayName("Functions should not be extracted as variables")
    void testGetVariablesWithFunctions() {
        List<String> tokens = Tokenizer.tokenize("sin(x) + cos(y)");
        var variables = ExpressionValidator.getVariables(tokens);
        
        assertEquals(2, variables.size());
        assertTrue(variables.contains("x"));
        assertTrue(variables.contains("y"));
        assertFalse(variables.contains("sin"));
        assertFalse(variables.contains("cos"));
    }
}
