package de.vonrauchhaupt.javatts.piperexe;

import de.vonrauchhaupt.javatts.AbstractFilePipelineNarrator;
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
    public void setup(@NotNull Properties properties) throws NarratorException {
        if (!properties.containsKey(PropertyKeysEnum.PIPER_EXE_HOME.name()))
            throw new NarratorException(NarratorErrorTypeEnum.PROPERTY_NOT_FOUND,
                    "Missing property '" + PropertyKeysEnum.PIPER_EXE_HOME.name() + "'");

        piperExeHome = Paths.get(properties.getProperty(PropertyKeysEnum.PIPER_EXE_HOME.name()));
        if (!Files.exists(piperExeHome)) {
            throw new NarratorException(NarratorErrorTypeEnum.INSTALLATION_NOT_FOUND,
                    "The '" + PropertyKeysEnum.PIPER_EXE_HOME.name() + "' property points to a non-existing directory: " + piperExeHome);
        }
        piperExeExecutable = piperExeHome.resolve("piper.exe");
        if (!Files.exists(piperExeExecutable)) {
            throw new NarratorException(NarratorErrorTypeEnum.INSTALLATION_NOT_FOUND,
                    "The piper executable '" + piperExeExecutable + "' cannot be found");
        }
    }

    @Override
    public Set<NarratorModelRecord> getModels() {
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
                    LOGGER.warn("Model file not complete. The model file " + modelFilePath + " is missing or not a regular file.");
                    continue;
                }

                models.add(extractModelInfo(modelFile, configFile));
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
    public void setModel(NarratorModelRecord model) {
        super.setModel(model);
        voiceOfModel = new SpeakerVoiceRecord(model.name(), model.languages().getFirst(), model.name(), null, null);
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
        Path outputFile = newOutputWavPath(piperExeHome);
        NarratorModelRecord model = getModel();
        ProcessBuilder piperProcessBuilder = createPiperProcessBuilder(
                "--model",
                model.path().toAbsolutePath().toString(),
                "--output_file",
                outputFile.toAbsolutePath().toString(),
                text
        );
        leechFileFromProcessBuilder(piperProcessBuilder,
                text,
                outputFile);
        return outputFile;
    }

    private NarratorModelRecord extractModelInfo(Path modelFile, Path configFile) {
        JsonNode rootNode = OBJECT_MAPPER.readTree(configFile.toFile());
        JsonNode languagesNode = rootNode.get("language").get("family");
        JsonNode modelNameNode = rootNode.get("dataset");
        JsonNode sampleRateNode = rootNode.get("audio").get("sample_rate");
        return new NarratorModelRecord(modelNameNode.stringValue().trim(),
                modelFile,
                List.of(Locale.forLanguageTag(languagesNode.stringValue().trim())),
                sampleRateNode.intValue());
    }

}
