import token.Token;
import token.TokenType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Scanner {

    private static final HashMap<String, TokenType> keywords = new HashMap<>();

    private final String input;
    private final List<Token> tokens = new ArrayList<>();

    private int startPos = 0;
    private int curPos = 0;
    private int curLine = 1;


    static {
        keywords.put("false", TokenType.FALSE);
        keywords.put("true", TokenType.TRUE);
        keywords.put("if", TokenType.IF);
        keywords.put("else", TokenType.ELSE);
        keywords.put("print", TokenType.PRINT);
        keywords.put("return", TokenType.RETURN);
        keywords.put("var", TokenType.VAR);
        keywords.put("while", TokenType.WHILE);
        keywords.put("for", TokenType.FOR);
    }

    public Scanner(String input) {
        this.input = input;
    }

    public List<Token> scanTokens() {
        while (!isAtEnd()) {
            startPos = curPos;
            scanToken();
        }

        tokens.add(new Token(TokenType.EOF, "", null, curLine));
        return tokens;
    }

    private void scanToken() {
        char c = advance();
        switch (c) {
            case '(': addToken(TokenType.LEFT_PAREN); break;
            case ')': addToken(TokenType.RIGHT_PAREN); break;
            case '{': addToken(TokenType.LEFT_BRACE); break;
            case '}': addToken(TokenType.RIGHT_BRACE); break;
            case ',': addToken(TokenType.COMMA); break;
            case '.': addToken(TokenType.DOT); break;
            case '-': addToken(TokenType.MINUS); break;
            case '+': addToken(TokenType.PLUS); break;
            case ';': addToken(TokenType.SEMICOLON); break;
            case '*': addToken(TokenType.STAR); break;
            case '|': {
                if (matchNext('|')) {
                    addToken(TokenType.OR);
                    break;
                }
                Interpreter.unrecoverableError(curLine, "Unexpected character '" + c + "'", ExitErrorCode.UNEXPECTED_CHARACTER);
            }
            case '&': {
                if (matchNext('&')) {
                    addToken(TokenType.AND);
                    break;
                }
                Interpreter.unrecoverableError(curLine, "Unexpected character '" + c + "'", ExitErrorCode.UNEXPECTED_CHARACTER);
            }

            case '/': slashOrComment(); break;

            case '!': addToken(matchNext('=') ? TokenType.BANG_EQUAL : TokenType.BANG); break;
            case '=': addToken(matchNext('=') ? TokenType.EQUAL_EQUAL : TokenType.EQUAL); break;
            case '>': addToken(matchNext('=') ? TokenType.GREATER_EQUAL : TokenType.GREATER); break;
            case '<': addToken(matchNext('=') ? TokenType.LESS_EQUAL : TokenType.LESS); break;

            case '"': string(); break;

            case '\n': curLine++; break;
            case ' ':
            case '\r':
            case '\t': break;

            default: {
                if (isDigit(c)) {
                    number();
                } else if (isAlpha(c)) {
                    identifier();
                } else {
                    Interpreter.unrecoverableError(curLine, "Unexpected character '" + c + "'", ExitErrorCode.UNEXPECTED_CHARACTER);
                }
                break;
            }
        }
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private boolean isAlpha(char c) {
        return (c >= 'a' && c <= 'z') ||
                (c >= 'A' && c <= 'Z') ||
                c == '_';
    }

    private boolean isAlphanumeric(char c) {
        return isAlpha(c) || isDigit(c);
    }

    private boolean isAtEnd() {
        return curPos >= input.length();
    }

    private char advance() {
        return input.charAt(curPos++);
    }

    private char peek() {
        if (isAtEnd()) return '\0';
        return input.charAt(curPos);
    }

    private char peekNext() {
        if (curPos + 1 >= input.length()) return '\0';
        return input.charAt(curPos + 1);
    }

    private boolean matchNext(char expected) {
        if (isAtEnd() || input.charAt(curPos) != expected) return false;
        curPos++;
        return true;
    }

    private void addToken(TokenType type) {
        addToken(type, null);
    }

    private void addToken(TokenType type, Object literal) {
        tokens.add(new Token(type, input.substring(startPos, curPos), literal, curLine));
    }

    private void slashOrComment() {
        if (matchNext('/')) {
            while (peek() != '\n' && !isAtEnd()) advance();
        } else {
            addToken(TokenType.SLASH);
        }
    }

    private void string() {
        while (peek() != '"' && !isAtEnd()) {
            if (peek() == '\n') curLine++;
            advance();
        }

        if (isAtEnd()) {
            Interpreter.unrecoverableError(curLine, "Unterminated string", ExitErrorCode.INVALID_FORMAT);
            return;
        }

        advance();

        addToken(TokenType.STRING, input.substring(startPos + 1, curPos - 1));
    }

    private void number() {
        while (isDigit(peek())) advance();

        if (peek() == '.' && isDigit(peekNext())) {
            advance();
            while (isDigit(peek())) advance();
        }

        addToken(TokenType.NUMBER, Double.parseDouble(input.substring(startPos, curPos)));
    }

    private void identifier() {
        while (isAlphanumeric(peek())) advance();

        TokenType type = keywords.get(input.substring(startPos, curPos));
        if (type == null) type = TokenType.IDENTIFIER;
        addToken(type);
    }

}