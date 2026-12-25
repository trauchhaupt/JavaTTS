package de.vonrauchhaupt.javatts.phonon;

import de.vonrauchhaupt.javatts.AbstractFilePipelineNarrator;
import de.vonrauchhaupt.javatts.PropertyKeysEnum;
import de.vonrauchhaupt.javatts.helper.JsonHelper;
import de.vonrauchhaupt.javatts.helper.StreamHelper;
import de.vonrauchhaupt.javatts.model.NarratorErrorTypeEnum;
import de.vonrauchhaupt.javatts.model.NarratorException;
import de.vonrauchhaupt.javatts.model.NarratorModelRecord;
import de.vonrauchhaupt.javatts.model.SpeakerVoiceRecord;
import jakarta.validation.constraints.NotNull;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class PhononTextNarrator extends AbstractFilePipelineNarrator {

    private static final Logger LOGGER = LogManager.getLogger(PhononTextNarrator.class);
    // Matches: <name> <whitespace> <lang> <whitespace> <id> <whitespace> <description>
    private static final Pattern LINE_PATTERN_VOICES_LIST = Pattern.compile("^(\\S+)\\s+(\\S+)\\s+(\\S+)\\s+(.*)$");
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private Path PhononHome;
    private Path PhononExecutable;

    private static Set<SpeakerVoiceRecord> parseVoices(String output) {
        Set<SpeakerVoiceRecord> voices = new LinkedHashSet<>();
        if (output == null || output.isBlank()) {
            return voices;
        }

        String[] lines = output.split("\\R");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }

            Matcher matcher = LINE_PATTERN_VOICES_LIST.matcher(trimmed);
            if (matcher.matches()) {
                voices.add(new SpeakerVoiceRecord(
                        matcher.group(1),
                        Locale.forLanguageTag(matcher.group(2)),
                        matcher.group(3),
                        null,
                        matcher.group(4).trim()
                ));
            } else {
                System.err.println("Skipping unparseable speaker line: " + line);
            }
        }

        return voices;
    }

    public void setup(@NotNull Properties properties) throws NarratorException {
        if (!properties.containsKey(PropertyKeysEnum.PHONON_HOME.name()))
            throw new NarratorException(NarratorErrorTypeEnum.PROPERTY_NOT_FOUND,
                    "Missing property '" + PropertyKeysEnum.PHONON_HOME.name() + "'");

        PhononHome = Paths.get(properties.getProperty(PropertyKeysEnum.PHONON_HOME.name()));
        if (!Files.exists(PhononHome)) {
            throw new NarratorException(NarratorErrorTypeEnum.INSTALLATION_NOT_FOUND,
                    "The '" + PropertyKeysEnum.PHONON_HOME.name() + "' property points to a non-existing directory: " + PhononHome);
        }
        PhononExecutable = PhononHome.resolve("ptts.exe");
        if (!Files.exists(PhononExecutable)) {
            throw new NarratorException(NarratorErrorTypeEnum.INSTALLATION_NOT_FOUND,
                    "The Phonon executable '" + PhononExecutable + "' cannot be found");
        }
    }

    @Override
    public Set<NarratorModelRecord> getModels() {
        Path modelsDirectory = PhononHome.resolve("models");
        if (!Files.exists(modelsDirectory)) {
            throw new NarratorException(NarratorErrorTypeEnum.NO_MODEL_FOUND, "The model directory '" + modelsDirectory + "' cannot be found");
        }
        Set<NarratorModelRecord> models = new LinkedHashSet<>();

        try (Stream<Path> entries = Files.list(modelsDirectory)) {
            List<Path> modelDirs = entries
                    .filter(Files::isDirectory)
                    .toList();
            for (Path modelDir : modelDirs) {
                Path configFile = modelDir.resolve("config.json");
                if (!Files.isRegularFile(configFile)) {
                    continue;
                }
                String modelName = modelDir.getFileName().toString();
                List<Locale> languages = extractLanguages(configFile);

                // Adjust the constructor arguments to match your NarratorModelRecord definition
                models.add(new NarratorModelRecord(modelName, modelDir, languages, -1));
            }
        } catch (IOException e) {
            throw new NarratorException(
                    NarratorErrorTypeEnum.NO_MODEL_FOUND,
                    "Failed to scan model directory '" + modelsDirectory + "'",
                    e
            );
        }

        return models;
    }

    @Override
    public String getDefaultModelName() {
        return "models--gradium--phonon-40m-de";
    }

    private List<Locale> extractLanguages(Path configFile) throws IOException {
        JsonNode rootNode = OBJECT_MAPPER.readTree(configFile.toFile());
        JsonNode languagesNode = rootNode.get("languages");

        if (languagesNode == null || !languagesNode.isArray()) {
            return List.of();
        }

        List<Locale> languages = new ArrayList<>();
        for (JsonNode entry : languagesNode) {
            if (entry != null && entry.isString()) {
                languages.add(Locale.forLanguageTag(JsonHelper.textAnyways(entry)
                        .trim()
                        .toLowerCase(Locale.ROOT)));
            }
        }
        return languages;
    }

    private ProcessBuilder createPhononProcessBuilder(String... parameters) {
        List<String> commands = new ArrayList<>();
        commands.add(PhononExecutable.toAbsolutePath().toString());
        commands.add("--model");
        commands.add(getModel().path().toAbsolutePath().toString());
        commands.addAll(List.of(parameters));
        ProcessBuilder returnValue = new ProcessBuilder(commands);
        returnValue.directory(PhononHome.toFile());
        return returnValue;
    }

    @Override
    public Set<SpeakerVoiceRecord> getVoices() {
        int exitValue = 0;
        String errorOutput = "";
        String standardOutput = "";
        ProcessBuilder PhononProcessBuilder = createPhononProcessBuilder("--list-voices");
        try {
            Process PhononProcess = PhononProcessBuilder.start();
            CompletableFuture<String> stderrFuture = CompletableFuture.supplyAsync(() ->
                    StreamHelper.readAll(PhononProcess.getErrorStream()));
            CompletableFuture<String> stdoutFuture = CompletableFuture.supplyAsync(() ->
                    StreamHelper.readAll(PhononProcess.getInputStream()));
            PhononProcess.waitFor();
            errorOutput = stderrFuture.join();
            standardOutput = stdoutFuture.join();

            if (!errorOutput.isEmpty()) {
                System.err.println(errorOutput);
            }
            exitValue = PhononProcess.exitValue();
        } catch (Exception e) {
            throw new NarratorException(NarratorErrorTypeEnum.EXECUTION_FAILED,
                    "Command  " + PhononProcessBuilder.command() + " failed with an Exception", e);
        }


        if (exitValue != 0)
            throw new NarratorException(NarratorErrorTypeEnum.EXECUTION_FAILED,
                    "Command  " + PhononProcessBuilder.command() + " failed with error code " + exitValue);

        Set<SpeakerVoiceRecord> allVoices = parseVoices(standardOutput);
        return allVoices.stream()
                .filter(x -> getModel().languages().contains(x.language()))
                .collect(Collectors.toSet());
    }

    @Override
    public String getDefaultVoiceName() {
        return "Jule";
    }

    @Override
    public Path prepareNarration(String text) {
        if (text == null || text.isBlank())
            return null;
        Path outputFile = newOutputWavPath(PhononHome);
        SpeakerVoiceRecord curVoice = getVoice();
        ProcessBuilder PhononProcessBuilder = createPhononProcessBuilder("--lang",
                curVoice.language().getLanguage(),
                "--voice",
                curVoice.name(),
                "-o",
                outputFile.toAbsolutePath().toString(),
                text);
        leechFileFromProcessBuilder(PhononProcessBuilder,
                null,
                outputFile);
        return outputFile;
    }


    @Override
    protected Logger logger() {
        return LOGGER;
    }
}
