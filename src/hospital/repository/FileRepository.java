package hospital.repository;

import hospital.exception.StorageException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

//data managment layer owns the full load/save/delete logic
//sublasses only provides toline ,fromline,idof
/**
 * Template Method: this class owns loading/saving (temp file + move, rollback on failure);
 * subclasses only say how one entity becomes one text line and back.
 */
public abstract class FileRepository<T> implements Repository<T> {
    protected final Path filePath;
    protected final List<T> items = new ArrayList<>();
    protected FileRepository(Path filePath) throws StorageException {
        this(filePath, true);
    }

    protected FileRepository(Path filePath, boolean loadNow) throws StorageException {
        this.filePath = filePath;
        if (loadNow) loadFromFile();
    }

    protected abstract String toLine(T entity);
    protected abstract T fromLine(String line) throws StorageException;
    protected abstract String idOf(T entity);

    protected void loadFromFile() throws StorageException {
        items.clear();
        if (!Files.exists(filePath)) return; // first run
        try {
            for (String line : Files.readAllLines(filePath, StandardCharsets.UTF_8)) {
                if (!line.isBlank()) items.add(fromLine(line));
            }
        } catch (IOException e) {
            items.clear();
            throw new StorageException("Cannot read data file: " + filePath, e);
        }
    }

    protected void writeToFile() throws StorageException {
        try {
            List<String> lines = new ArrayList<>();
            for (T item : items) lines.add(toLine(item));
            Path parent = filePath.toAbsolutePath().getParent();
            Files.createDirectories(parent);
            Path tmp = parent.resolve(filePath.getFileName() + ".tmp");
            Files.write(tmp, lines, StandardCharsets.UTF_8);
            Files.move(tmp, filePath, StandardCopyOption.REPLACE_EXISTING); // old file stays intact if writing failed
        } catch (IOException e) {
            throw new StorageException("Cannot save data file: " + filePath, e);
        }
    }

    private int indexOf(String id) {
        for (int i = 0; i < items.size(); i++) if (idOf(items.get(i)).equals(id)) return i;
        return -1;
    }
    // collects all stored IDs so subclasses can pass them to IdGenerator
    protected synchronized List<String> allIds() {
        List<String> ids = new ArrayList<>();
        for (T item : items) ids.add(idOf(item));
        return ids;
    }

    @Override public synchronized void save(T entity) throws StorageException {
        List<T> backup = new ArrayList<>(items);
        int idx = indexOf(idOf(entity));
        if (idx >= 0) items.set(idx, entity); else items.add(entity);
        try {
            writeToFile();
        } catch (StorageException e) {          // keep memory identical to disk
            items.clear();
            items.addAll(backup);
            throw e;
        }
    }

    @Override public synchronized T findById(String id) {
        int idx = indexOf(id);
        return idx >= 0 ? items.get(idx) : null;
    }

    @Override public synchronized List<T> findAll() { return new ArrayList<>(items); }

    @Override public synchronized void delete(String id) throws StorageException {
        int idx = indexOf(id);
        if (idx < 0) return;
        List<T> backup = new ArrayList<>(items);
        items.remove(idx);
        try {
            writeToFile();
        } catch (StorageException e) {
            items.clear();
            items.addAll(backup);
            throw e;
        }
    }
}
