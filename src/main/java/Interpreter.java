import token.Token;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Interpreter {

    public static void main(String[] args) {
        if (args.length != 1) {
            sysError((args.length < 1 ? "No" : "Too many") + " arguments passed to interpreter");
            System.exit(ExitErrorCode.CMD_INVALID_USAGE);
        }

        try {
            run(Files.readString(Paths.get(args[0]), Charset.defaultCharset()));
        } catch (IOException exception) {
            sysError(exception.getMessage());
            System.exit(ExitErrorCode.FILE_NOT_FOUND);
        }
    }

    private static void run(String source) {
        Scanner scanner = new Scanner(source);

        for (Token token : scanner.scanTokens()) {
            System.out.println(token);
        }
    }


    public static void sysError(String message) {
        System.err.println("Error: " + message);
    }

    public static void error(int line, String message) {
        System.err.println("Error in line " + line + ": " + message);
    }

    public static void unrecoverableError(int line, String message, int exitCode) {
        error(line, message);
        System.exit(exitCode);
    }

}
