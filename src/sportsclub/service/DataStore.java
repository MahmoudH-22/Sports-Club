package sportsclub.service;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import sportsclub.exception.DataStoreException;

public class DataStore {

    public static final String DEFAULT_FILE = "data" + File.separator + "club.dat";

    private final File file;

    public DataStore() {
        this(new File(DEFAULT_FILE));
    }

    public DataStore(File file) {
        if (file == null) {
            throw new IllegalArgumentException("File cannot be null");
        }
        this.file = file;
    }

    public File getFile() {
        return file;
    }

    public boolean exists() {
        return file.isFile();
    }

    public synchronized void save(Club club) throws DataStoreException {
        if (club == null) {
            throw new IllegalArgumentException("Club cannot be null");
        }
        File folder = file.getAbsoluteFile().getParentFile();
        if (folder != null && !folder.isDirectory() && !folder.mkdirs()) {
            throw new DataStoreException("Could not create the folder " + folder);
        }
        File temp = new File(file.getAbsolutePath() + ".tmp");
        try (FileOutputStream fileOut = new FileOutputStream(temp);
             ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(fileOut))) {
            synchronized (club) {
                out.writeObject(club);
            }
        } catch (IOException e) {
            temp.delete();
            throw new DataStoreException("Could not save the club data: " + e.getMessage(), e);
        }
        try {
            Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new DataStoreException("Could not replace the save file: " + e.getMessage(), e);
        }
    }

    public synchronized Club load() throws DataStoreException {
        try (FileInputStream fileIn = new FileInputStream(file);
             ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(fileIn))) {
            Object data = in.readObject();
            if (!(data instanceof Club)) {
                throw new DataStoreException("The save file does not contain club data");
            }
            Club club = (Club) data;
            club.restoreCounters();
            return club;
        } catch (IOException e) {
            throw new DataStoreException("Could not read " + file.getName() + ": " + e.getMessage(), e);
        } catch (ClassNotFoundException e) {
            throw new DataStoreException("The save file is from a different version of the app", e);
        }
    }
}
