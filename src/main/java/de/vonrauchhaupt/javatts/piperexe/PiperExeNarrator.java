package de.vonrauchhaupt.javatts.piperexe;

import de.vonrauchhaupt.javatts.AbstractFilePipelineNarrator;
import de.vonrauchhaupt.javatts.ITextNarrator;
import de.vonrauchhaupt.javatts.PropertyKeysEnum;
import de.vonrauchhaupt.javatts.helper.FileHelper;
import de.vonrauchhaupt.javatts.model.NarratorErrorTypeEnum;
import de.vonrauchhaupt.javatts.model.NarratorException;
import de.vonrauchhaupt.javatts.model.NarratorModelRecord;
import de.vonrauchhaupt.javatts.model.SpeakerVoiceRecord;
import jakarta.validation.constraints.NotNull;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class PiperExeNarrator extends AbstractFilePipelineNarrator {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final Logger LOGGER = LogManager.getLogger(PiperExeNarrator.class);
    private Path piperExeHome;
    private Path piperExeExecutable;
    private SpeakerVoiceRecord voiceOfModel;

    @Override
    public boolean checkIfPresent() {
        return Files.exists(piperExeExecutable);
    }

    @Override
    public void setup(@NotNull Properties properties) throws NarratorException {

        if (!properties.containsKey(PropertyKeysEnum.PIPER_EXE_HOME.name())) {
            LOGGER.error("Missing property '" + PropertyKeysEnum.PIPER_EXE_HOME.name() + "'");
            return;
        }
        piperExeHome = Paths.get(properties.getProperty(PropertyKeysEnum.PIPER_EXE_HOME.name()));
        piperExeExecutable = piperExeHome.resolve("piper.exe");
    }

    @Override
    public Set<NarratorModelRecord> getModels() {
        assertOnline();
        Path modelsDirectory = piperExeHome.resolve("models");
        if (!Files.exists(modelsDirectory)) {
            throw new NarratorException(NarratorErrorTypeEnum.NO_MODEL_FOUND, "The model directory '" + modelsDirectory + "' cannot be found");
        }

        Set<NarratorModelRecord> models = new LinkedHashSet<>();

        try {
            List<Path> configFiles = FileHelper.find(modelsDirectory, ".onnx.json");
            for (Path configFile : configFiles) {
                String modelFilePath = configFile.toAbsolutePath().toString();
                modelFilePath = modelFilePath.substring(0, modelFilePath.lastIndexOf(".json"));
                Path modelFile = Paths.get(modelFilePath);
                if (!Files.exists(modelFile) || !Files.isRegularFile(modelFile)) {
                    LOGGER.warn("Model file not complete. The model file {} is missing or not a regular file.", modelFilePath);
                    continue;
                }
                NarratorModelRecord narratorModelRecord = extractModelInfo(modelFile, configFile);
                if (narratorModelRecord != null)
                    models.add(narratorModelRecord);
            }
        } catch (Exception e) {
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
        return "cori";
    }

    @Override
    public ITextNarrator setModel(@NotNull NarratorModelRecord model) {
        if (this.model != null && this.model.equals(model))
            return this;
        super.setModel(model);
        voiceOfModel = new SpeakerVoiceRecord(model.name(), model.languages().getFirst(), model.name(), null, null);
        return this;
    }

    @Override
    protected Logger logger() {
        return LOGGER;
    }

    @Override
    public Set<SpeakerVoiceRecord> getVoices() {
        getModel();
        return Set.of(voiceOfModel);
    }

    @Override
    public String getDefaultVoiceName() {
        return "cori";
    }

    private ProcessBuilder createPiperProcessBuilder(String... parameters) {
        List<String> commands = new ArrayList<>();
        commands.add(piperExeExecutable.toAbsolutePath().toString());
        commands.add("--model");
        commands.add(getModel().path().toAbsolutePath().toString());
        commands.addAll(List.of(parameters));
        ProcessBuilder returnValue = new ProcessBuilder(commands);
        returnValue.directory(piperExeHome.toFile());
        return returnValue;
    }


    @Override
    public Object prepareNarration(String text) {
        assertOnline();
        Path outputFile = newOutputWavPath(piperExeHome);
        NarratorModelRecord model = getModel();
        String cleadNarrationText = cleanNarrationText(text);
        ProcessBuilder piperProcessBuilder = createPiperProcessBuilder(
                "--model",
                model.path().toAbsolutePath().toString(),
                "--output_file",
                outputFile.toAbsolutePath().toString(),
                cleadNarrationText);
        leechFileFromProcessBuilder(piperProcessBuilder,
                text,
                outputFile);
        return outputFile;
    }

    private NarratorModelRecord extractModelInfo(@NotNull Path modelFile, @NotNull Path configFile) {
        Objects.requireNonNull(modelFile);
        Objects.requireNonNull(configFile);
        JsonNode rootNode = OBJECT_MAPPER.readTree(configFile.toFile());
        JsonNode languagesNode = rootNode.get("language").get("family");
        JsonNode modelNameNode = rootNode.get("dataset");
        JsonNode sampleRateNode = rootNode.get("audio").get("sample_rate");
        if (modelNameNode == null) {
            LOGGER.warn("Model name is missing in config file {}", configFile);
            return null;
        }
        String modelName = modelNameNode.stringValue();
        if (modelName == null || modelName.isBlank()) {
            LOGGER.warn("Model name is empty in config file {}", configFile);
            return null;
        }
        modelName = modelName.trim();
        Locale language;
        if (languagesNode == null || languagesNode.stringValue() == null || languagesNode.stringValue().isBlank()) {
            LOGGER.warn("Language is missing in config file {} - using ENGLISH", configFile);
            language = Locale.ENGLISH;
        } else {
            String languageCode = languagesNode.stringValue().trim();
            language = Locale.forLanguageTag(languageCode);
            if (language == null) {
                LOGGER.warn("Language is nonsense ({}) in config file {} - using ENGLISH", languageCode, configFile);
                language = Locale.ENGLISH;
            }
        }
        final int sampleRate;
        if (sampleRateNode == null || sampleRateNode.intValue() <= 0) {
            LOGGER.warn("Sample rate is missing in config file {} - using 16000", configFile);
            sampleRate = 16000;
        } else {
            sampleRate = sampleRateNode.intValue();
        }

        return new NarratorModelRecord(modelName.trim(),
                modelFile,
                List.of(language),
                sampleRate);
    }

}
