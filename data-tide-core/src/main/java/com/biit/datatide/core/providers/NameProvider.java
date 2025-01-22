package com.biit.datatide.core.providers;

import com.biit.datatide.logger.DataTideLogger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

@Service
public class NameProvider {
    private static final String NAMES_FOLDER = "names";
    private static final String MALE_NAMES_FILE = "male-names.txt";
    private static final String FEMALE_NAMES_FILE = "female-names.txt";
    private static final String LASTNAMES_FILE = "lastnames.txt";

    private static final int PERCENTAGE = 100;
    private static final int MALE_PERCENTAGE = 50;

    private static final String EMAIL_DOMAIN = "@test.com";

    public static final Random RANDOM = new Random();

    private List<String> maleNames;
    private List<String> femaleNames;
    private List<String> lastNames;

    @Value("${name.samples}")
    private String outputFolder;

    public NameProvider() {
    }

    @PostConstruct
    public void init() throws URISyntaxException, IOException {
        try {
            initDataFromFolder();
        } catch (Exception e) {
            if (e instanceof NoSuchFileException) {
                DataTideLogger.warning(this.getClass(), "File '" + e.getMessage() + "' not found!");
            } else {
                DataTideLogger.errorMessage(this.getClass(), e);
            }
            initDataFromResources();
        }
    }


    private void initDataFromResources() throws URISyntaxException, IOException {
        final String maleNamesContent = Files.readString(Paths.get(getClass().getClassLoader()
                .getResource(NAMES_FOLDER + File.separator + MALE_NAMES_FILE).toURI()));
        maleNames = Stream.of(maleNamesContent.split(",", -1)).map(String::trim).toList();

        final String femaleNamesContent = Files.readString(Paths.get(getClass().getClassLoader()
                .getResource(NAMES_FOLDER + File.separator + FEMALE_NAMES_FILE).toURI()));
        femaleNames = Stream.of(femaleNamesContent.split(",", -1)).map(String::trim).toList();

        final String lastNamesContent = Files.readString(Paths.get(getClass().getClassLoader()
                .getResource(NAMES_FOLDER + File.separator + LASTNAMES_FILE).toURI()));
        lastNames = Stream.of(lastNamesContent.split(",", -1)).map(String::trim).toList();
    }


    private void initDataFromFolder() throws IOException {
        DataTideLogger.info(this.getClass(), "Reading files from '" + outputFolder + "'.");
        final String maleNamesContent = Files.readString(Paths.get(outputFolder + File.separator + MALE_NAMES_FILE));
        maleNames = Stream.of(maleNamesContent.split(",", -1)).map(String::trim).toList();

        final String femaleNamesContent = Files.readString(Paths.get(outputFolder + File.separator + FEMALE_NAMES_FILE));
        femaleNames = Stream.of(femaleNamesContent.split(",", -1)).map(String::trim).toList();

        final String lastNamesContent = Files.readString(Paths.get(outputFolder + File.separator + LASTNAMES_FILE));
        lastNames = Stream.of(lastNamesContent.split(",", -1)).map(String::trim).toList();
    }


    public String getName() {
        final String name;
        if (RANDOM.nextInt(PERCENTAGE) < MALE_PERCENTAGE) {
            name = maleNames.get(RANDOM.nextInt(maleNames.size()));
        } else {
            name = femaleNames.get(RANDOM.nextInt(femaleNames.size()));
        }
        if (name == null || name.isBlank()) {
            return getName();
        }
        return name;
    }


    public String getLastname() {
        final String lastname = lastNames.get(RANDOM.nextInt(lastNames.size()));
        if (lastname == null || lastname.isBlank()) {
            return getLastname();
        }
        return lastname;
    }


    public String getUsername(String name, String lastname) {
        return (name + lastname).replaceAll("[^a-zA-Z0-9]", "");
    }

    public String getEmail(String name, String lastname) {
        return (name.trim() + "." + lastname.trim()).toLowerCase().replaceAll("[^a-zA-Z0-9]", ".") + EMAIL_DOMAIN;
    }

    public List<String> getMaleNames() {
        return maleNames;
    }

    public void setMaleNames(List<String> maleNames) {
        this.maleNames = maleNames;
    }

    public List<String> getFemaleNames() {
        return femaleNames;
    }

    public void setFemaleNames(List<String> femaleNames) {
        this.femaleNames = femaleNames;
    }

    public List<String> getLastNames() {
        return lastNames;
    }

    public void setLastNames(List<String> lastNames) {
        this.lastNames = lastNames;
    }
}
