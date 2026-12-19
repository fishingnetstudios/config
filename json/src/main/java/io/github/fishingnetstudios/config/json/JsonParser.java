package io.github.fishingnetstudios.config.json;

import io.github.fishingnetstudios.config.SchemalessDictionary;
import io.github.fishingnetstudios.config.json.error.MalformedJsonException;
import java.io.IOException;
import java.io.Reader;
import java.math.BigInteger;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Parses one JSON value from a character stream. Arrays preserve null elements.
 * Config dictionaries omit null-valued members. Integers outside the int range
 * use BigInteger, and fractional or exponential numbers use finite doubles.
 */
public class JsonParser {
  private final Reader reader;
  private final StringBuilder buffer = new StringBuilder();
  private int currentChar;
  private int pos = -1;

  /**
   * Constructs a new {@code JsonParser} with the specified reader.
   *
   * @param reader the {@code Reader} from which JSON text will be read
   */
  public JsonParser(@NotNull Reader reader) {
    this.reader = reader;
  }

  // Utilities

  private boolean isWhitespace(int c) {
    return c == ' ' || c == '\t' || c == '\n' || c == '\r';
  }

  private void readChar() throws IOException {
    if (currentChar == -1) return;
    pos++;
    currentChar = reader.read();
  }

  private void nextNonWhitespaceChar() throws IOException {
    do {
      readChar();
    } while (currentChar != -1 && isWhitespace(currentChar));
  }

  private void skipWhitespace() throws IOException {
    if (isWhitespace(currentChar)) nextNonWhitespaceChar();
  }

  private void expectCurrentChar(int expected) throws IOException {
    if (currentChar != expected) errorUnexpectedChar(expected);
  }

  private String errorMessage(String s) {
    return s + " at position " + pos;
  }

  private String formatChar(int codepoint) {
    if (Character.isValidCodePoint(codepoint))
      return "U+" + Integer.toHexString(codepoint) + " ('" + (char) codepoint + "')";
    return "U+" + Integer.toHexString(codepoint);
  }

  private void errorUnexpectedChar() throws IOException {
    throw new MalformedJsonException(
        errorMessage("Unexpected character: " + formatChar(currentChar)));
  }

  private void errorUnexpectedChar(int expected) throws IOException {
    throw new MalformedJsonException(
        errorMessage(
            "Unexpected character: "
                + formatChar(currentChar)
                + ", expected "
                + formatChar(expected)));
  }

  // Parse

  /**
   * Parses the given JSON text and returns the corresponding object.
   * @return the parsed object (JSON object, array, string, number, boolean) or {@code null}
   * @throws IOException if an I/O error occurs
   */
  public @Nullable Object parse() throws IOException {
    nextNonWhitespaceChar();
    Object value = readValue();
    skipWhitespace();
    expectCurrentChar(-1);
    return value;
  }

  private static final class Container {
    final SchemalessDictionary object;
    final ArrayList<Object> array;
    final char close;
    String key;

    Container(boolean isObject) {
      object = isObject ? new SchemalessDictionary() : null;
      array = isObject ? null : new ArrayList<>();
      close = isObject ? '}' : ']';
    }

    void add(Object value) {
      if (object != null) object.put(key, value);
      else array.add(value);
    }

    Object finish() {
      return object != null ? object : array.toArray();
    }
  }

  private Object readValue() throws IOException {
    Deque<Container> stack = new ArrayDeque<>();
    while (true) {
      Object value;
      if (currentChar == '{' || currentChar == '[') {
        Container container = new Container(currentChar == '{');
        nextNonWhitespaceChar();
        if (currentChar != container.close) {
          stack.push(container);
          readKeyIfObject(container);
          continue;
        }
        value = container.finish();
        nextNonWhitespaceChar();
      } else {
        value = readScalar();
      }

      // A completed value may close several enclosing containers.
      while (true) {
        if (stack.isEmpty()) return value;
        Container parent = stack.peek();
        parent.add(value);
        if (currentChar == ',') {
          nextNonWhitespaceChar();
          readKeyIfObject(parent);
          break;
        }
        expectCurrentChar(parent.close);
        stack.pop();
        value = parent.finish();
        nextNonWhitespaceChar();
      }
    }
  }

  private void readKeyIfObject(Container container) throws IOException {
    if (container.object == null) return;
    container.key = readString();
    expectCurrentChar(':');
    nextNonWhitespaceChar();
  }

  private Object readScalar() throws IOException {
    switch (currentChar) {
      case '"':
        return readString();
      case 't':
        return readLiteral("true", true);
      case 'f':
        return readLiteral("false", false);
      case 'n':
        return readLiteral("null", null);
      default:
        return readNumber();
    }
  }

  private String readString() throws IOException {
    expectCurrentChar('"');
    buffer.setLength(0);
    readChar();
    while (currentChar != '"') {
      if (currentChar < ' ') errorUnexpectedChar();
      if (currentChar == '\\') {
        readChar();
        buffer.append(readEscape());
      } else {
        buffer.append((char) currentChar);
      }
      readChar();
    }
    nextNonWhitespaceChar();
    return buffer.toString();
  }

  private char readEscape() throws IOException {
    switch (currentChar) {
      case '"':
      case '\\':
      case '/':
        return (char) currentChar;
      case 'b':
        return '\b';
      case 'f':
        return '\f';
      case 'n':
        return '\n';
      case 'r':
        return '\r';
      case 't':
        return '\t';
      case 'u':
        int unit = 0;
        for (int i = 0; i < 4; i++) {
          readChar();
          int digit = Character.digit(currentChar, 16);
          if (currentChar > 127 || digit < 0) errorUnexpectedChar();
          unit = unit * 16 + digit;
        }
        return (char) unit;
      default:
        throw new MalformedJsonException(errorMessage("Invalid string escape"));
    }
  }

  private Object readLiteral(String match, Object value) throws IOException {
    for (int i = 0; i < match.length(); i++) {
      expectCurrentChar(match.charAt(i));
      readChar();
    }
    skipWhitespace();
    return value;
  }

  private boolean consume(int c) throws IOException {
    if (currentChar != c) return false;
    buffer.append((char) c);
    readChar();
    return true;
  }

  private void readDigits() throws IOException {
    if (currentChar < '0' || currentChar > '9') errorUnexpectedChar();
    do {
      buffer.append((char) currentChar);
      readChar();
    } while (currentChar >= '0' && currentChar <= '9');
  }

  private Number readNumber() throws IOException {
    buffer.setLength(0);
    consume('-');
    if (!consume('0')) readDigits();
    boolean fraction = consume('.');
    if (fraction) readDigits();
    boolean exponent = consume('e') || consume('E');
    if (exponent) {
      if (!consume('+')) consume('-');
      readDigits();
    }
    skipWhitespace();

    String token = buffer.toString();
    if (fraction || exponent) {
      double number = Double.parseDouble(token);
      if (!Double.isFinite(number)) {
        throw new MalformedJsonException(errorMessage("Number out of range"));
      }
      return number;
    }
    try {
      return Integer.valueOf(token);
    } catch (NumberFormatException overflow) {
      return new BigInteger(token);
    }
  }
}
