import com.sun.source.util.JavacTask;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Parse every Java source with the JDK 25 compiler front end without resolving
 * any third-party dependencies. Does not run annotation processors or typecheck.
 */
public final class ParseJavaSources {
    public static void main(String[] args) throws Exception {
        final Path sourceRoot = Path.of("src/main/java");
        final List<Path> files;
        try (var stream = Files.walk(sourceRoot)) {
            files = stream
                    .filter(path -> path.toString().endsWith(".java"))
                    .sorted()
                    .toList();
        }

        final JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException("A full JDK is required");
        }

        final DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager fileManager = compiler.getStandardFileManager(
                diagnostics,
                Locale.ROOT,
                StandardCharsets.UTF_8
        )) {
            final JavacTask task = (JavacTask) compiler.getTask(
                    null,
                    fileManager,
                    diagnostics,
                    List.of("--release", "25", "-proc:none", "-Xmaxerrs", "10000"),
                    null,
                    fileManager.getJavaFileObjectsFromPaths(files)
            );
            task.parse();
        }

        final List<Diagnostic<? extends JavaFileObject>> errors = diagnostics.getDiagnostics()
                .stream()
                .filter(diagnostic -> diagnostic.getKind() == Diagnostic.Kind.ERROR)
                .toList();

        for (Diagnostic<? extends JavaFileObject> error : errors) {
            System.err.printf(
                    "%s:%d:%d %s%n",
                    error.getSource() == null ? "<unknown>" : error.getSource().getName(),
                    error.getLineNumber(),
                    error.getColumnNumber(),
                    error.getMessage(Locale.ROOT)
            );
        }

        System.out.printf("JDK 25 parsed %d Java source files; syntax errors: %d%n", files.size(), errors.size());
        if (!errors.isEmpty()) {
            System.exit(1);
        }
    }
}
