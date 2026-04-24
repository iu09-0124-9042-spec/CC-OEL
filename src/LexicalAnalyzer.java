import java.util.*;

public class LexicalAnalyzer {
    enum TokenType {
        KEYWORD, IDENTIFIER, INTEGER, FLOAT, STRING, 
        PLUS, MINUS, MULTIPLY, DIVIDE, ASSIGN, EQUAL, SEMICOLON, 
        LPAREN, RPAREN, LBRACE, RBRACE, EOF, UNKNOWN
    }
    
    public static class Token {
        TokenType type;
        String value;
        int line, col;
        
        Token(TokenType type, String value, int line, int col) {
            this.type = type;
            this.value = value;
            this.line = line;
            this.col = col;
        }
        
        @Override
        public String toString() {
            return String.format("Token(%s, '%s', L:%d C:%d)", type, value, line, col);
        }
    }
    
    private static final Set<String> KEYWORDS = new HashSet<>(Arrays.asList(
        "if", "else", "while", "for", "return", "int", "float", "void", "class", "public"
    ));
    
    String source;
    int pos, line, col;
    List<Token> tokens;
    
    public LexicalAnalyzer(String source) {
        this.source = source;
        this.pos = 0;
        this.line = 1;
        this.col = 1;
        this.tokens = new ArrayList<>();
    }
    
    public List<Token> tokenize() {
        while (pos < source.length()) {
            skipWhitespace();
            if (pos >= source.length()) break;
            
            if (peek() == '/' && peekNext() == '/') {
                skipLineComment();
                continue;
            }
            
            Token token = nextToken();
            if (token != null) tokens.add(token);
        }
        
        tokens.add(new Token(TokenType.EOF, "", line, col));
        return tokens;
    }
    
    private Token nextToken() {
        int startCol = col;
        char ch = peek();
        
        if (ch == '"') return readString(startCol);
        if (Character.isDigit(ch)) return readNumber(startCol);
        if (Character.isLetter(ch) || ch == '_') return readIdentifier(startCol);
        
        advance();
        switch (ch) {
            case '+': return new Token(TokenType.PLUS, "+", line, startCol);
            case '-': return new Token(TokenType.MINUS, "-", line, startCol);
            case '*': return new Token(TokenType.MULTIPLY, "*", line, startCol);
            case '/': return new Token(TokenType.DIVIDE, "/", line, startCol);
            case '=': 
                if (peek() == '=') { advance(); return new Token(TokenType.EQUAL, "==", line, startCol); }
                return new Token(TokenType.ASSIGN, "=", line, startCol);
            case ';': return new Token(TokenType.SEMICOLON, ";", line, startCol);
            case '(': return new Token(TokenType.LPAREN, "(", line, startCol);
            case ')': return new Token(TokenType.RPAREN, ")", line, startCol);
            case '{': return new Token(TokenType.LBRACE, "{", line, startCol);
            case '}': return new Token(TokenType.RBRACE, "}", line, startCol);
            default: return new Token(TokenType.UNKNOWN, String.valueOf(ch), line, startCol);
        }
    }
    
    private Token readString(int startCol) {
        advance();
        StringBuilder sb = new StringBuilder();
        while (pos < source.length() && peek() != '"') {
            sb.append(peek());
            advance();
        }
        if (pos < source.length()) advance();
        return new Token(TokenType.STRING, sb.toString(), line, startCol);
    }
    
    private Token readNumber(int startCol) {
        StringBuilder sb = new StringBuilder();
        boolean isFloat = false;
        
        while (pos < source.length() && (Character.isDigit(peek()) || peek() == '.')) {
            if (peek() == '.') isFloat = true;
            sb.append(peek());
            advance();
        }
        
        return new Token(isFloat ? TokenType.FLOAT : TokenType.INTEGER, sb.toString(), line, startCol);
    }
    
    private Token readIdentifier(int startCol) {
        StringBuilder sb = new StringBuilder();
        while (pos < source.length() && (Character.isLetterOrDigit(peek()) || peek() == '_')) {
            sb.append(peek());
            advance();
        }
        
        String text = sb.toString();
        TokenType type = KEYWORDS.contains(text) ? TokenType.KEYWORD : TokenType.IDENTIFIER;
        return new Token(type, text, line, startCol);
    }
    
    private void skipWhitespace() {
        while (pos < source.length() && Character.isWhitespace(peek())) {
            if (peek() == '\n') {
                line++;
                col = 0;
            }
            advance();
        }
    }
    
    private void skipLineComment() {
        while (pos < source.length() && peek() != '\n') advance();
    }
    
    private char peek() {
        return pos >= source.length() ? '\0' : source.charAt(pos);
    }
    
    private char peekNext() {
        return pos + 1 >= source.length() ? '\0' : source.charAt(pos + 1);
    }
    
    private void advance() {
        if (pos < source.length()) {
            if (source.charAt(pos) == '\n') {
                line++;
                col = 1;
            } else {
                col++;
            }
            pos++;
        }
    }
    
    public void printTokens() {
        tokens.forEach(System.out::println);
    }
}
