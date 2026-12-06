package duts.persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Persistencia local en archivo de texto: una línea por objeto. */
public class ArchivoTexto<T> implements IPersistencia<T> {
    private final Path ruta;
    private final Function<T, String> aLinea;
    private final Function<String, T> deLinea;
    private final List<String> lineasInvalidas = new ArrayList<>();

    public ArchivoTexto(String ruta, Function<T, String> aLinea, Function<String, T> deLinea) {
        this.ruta = Paths.get(ruta);
        this.aLinea = aLinea;
        this.deLinea = deLinea;
    }

    @Override
    public List<T> cargar() throws IOException {
        lineasInvalidas.clear();
        List<T> lista = new ArrayList<>();
        if (!Files.exists(ruta)) return lista;
        for (String linea : Files.readAllLines(ruta, StandardCharsets.UTF_8)) {
            if (linea.trim().isEmpty()) continue;
            try {
                lista.add(deLinea.apply(linea));
            } catch (RuntimeException e) {      // línea dañada: se omite y se reporta
                lineasInvalidas.add(linea);
            }
        }
        return lista;
    }

    @Override
    public void guardar(List<T> datos) throws IOException {
        Path abs = ruta.toAbsolutePath();
        Files.createDirectories(abs.getParent());
        List<String> lineas = new ArrayList<>();
        for (T d : datos) lineas.add(aLinea.apply(d));
        Path tmp = abs.resolveSibling(abs.getFileName() + ".tmp");
        Files.write(tmp, lineas, StandardCharsets.UTF_8);
        Files.move(tmp, abs, StandardCopyOption.REPLACE_EXISTING);
    }

    public List<String> getLineasInvalidas() { return lineasInvalidas; }
}
