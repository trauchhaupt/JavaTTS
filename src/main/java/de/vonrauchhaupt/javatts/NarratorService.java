package de.vonrauchhaupt.javatts;

import de.vonrauchhaupt.javatts.helper.StringHelper;
import de.vonrauchhaupt.javatts.kokorofastapi.KokoroFastApiTextNarrator;
import de.vonrauchhaupt.javatts.model.NarratorModelRecord;
import de.vonrauchhaupt.javatts.model.ProductModelVoiceInfo;
import de.vonrauchhaupt.javatts.model.SpeakerVoiceRecord;
import de.vonrauchhaupt.javatts.phonon.PhononTextNarrator;
import de.vonrauchhaupt.javatts.piperexe.PiperExeNarrator;
import jakarta.validation.constraints.NotNull;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings("unused")
public class NarratorService {
    private static final Logger LOGGER = LogManager.getLogger(NarratorService.class);
    private static final Properties properties = new Properties();
    private static final Object LOCK = new Object();
    private static final Map<TtsProductEnum, NarratorService> instances = new EnumMap<>(TtsProductEnum.class);
    private static final BlockingQueue<NarrationTextFragmentRecord> inputQueue = new LinkedBlockingQueue<>();
    private static final BlockingQueue<NarrationPreparedFragmentRecord> outputQueue = new LinkedBlockingQueue<>();
    private static Phaser pipelineInFlight = new Phaser(0); // >0 keeps the phaser alive when idle
    private static ExecutorService outputExecutor = null;
    private static ExecutorService inputExecutor = null;
    private static float tempo = 1.0f;
    private static AtomicInteger threadCounter = new AtomicInteger(1);
    private final ITextNarrator narrator;
    private static Map<String, Thread> currentNarratorThreads = new HashMap<>() ;

    private NarratorService(TtsProductEnum product) {
        if (product == TtsProductEnum.PHONON) {
            narrator = new PhononTextNarrator();
        } else if (product == TtsProductEnum.PIPER_EXE) {
            narrator = new PiperExeNarrator();
        } else if (product == TtsProductEnum.KOKORO_FAST_API) {
            narrator = new KokoroFastApiTextNarrator();
        } else {
            throw new IllegalArgumentException("Unsupported product: " + product);
        }
        narrator.setup(properties);
    }

    @NotNull
    public static Set<TtsProductEnum> getSupportedProducts() {
        Set<TtsProductEnum> supportedProducts = new HashSet<>();
        for (TtsProductEnum curTtsProduct : TtsProductEnum.values()) {
            if (getInstance(curTtsProduct).getNarrator().checkIfPresent())
                supportedProducts.add(curTtsProduct);
        }
        return supportedProducts;
    }

    @NotNull
    public static ProductModelVoiceInfo queryAllInfos() {
        ProductModelVoiceInfo returnValue = new ProductModelVoiceInfo();
        for (TtsProductEnum supportedProduct : getSupportedProducts()) {
            NarratorService curService = getInstance(supportedProduct);
            ITextNarrator curNarrator = curService.getNarrator();
            Set<NarratorModelRecord> models = curNarrator.getModels();
            for (NarratorModelRecord model : models) {
                curNarrator.setModel(model);
                Set<SpeakerVoiceRecord> voices = curNarrator.getVoices();
                for (SpeakerVoiceRecord voice : voices) {
                    returnValue.addSupportedProduct(supportedProduct, model, voice);
                }
            }
        }
        return returnValue;
    }

    public static NarratorService getInstance(@NotNull TtsProductEnum product) {
        Objects.requireNonNull(product);
        synchronized (LOCK) {
            if (NarratorService.inputExecutor == null) {
                NarratorService.inputExecutor = Executors.newSingleThreadExecutor(daemonThreadFactory("inputQueue"));
                NarratorService.inputExecutor.submit(NarratorService::runLoopToCheckInputQueue);
            }
            if (NarratorService.outputExecutor == null) {
                NarratorService.outputExecutor = Executors.newSingleThreadExecutor(daemonThreadFactory("outputQueue"));
                NarratorService.outputExecutor.submit(NarratorService::runLoopToCheckOutputQueue);
            }
        }
        return instances.computeIfAbsent(product, NarratorService::new);
    }

    private static ThreadFactory daemonThreadFactory(String queueName) {
        return runnable -> {
            Thread thread = new Thread(runnable, "NarratorService (" + queueName + ")-" + threadCounter.getAndIncrement());
            thread.setDaemon(true);
            currentNarratorThreads.put(queueName, thread);
            return thread;
        };
    }

    private static void runLoopToCheckInputQueue() {
        while (!Thread.currentThread().isInterrupted() && Thread.currentThread().equals(currentNarratorThreads.get("inputQueue"))) {
            // Blocks (sleeps) efficiently until an item is available
            boolean handedOff = false;
            NarrationTextFragmentRecord item = null;
            try {
                item = inputQueue.take();
                item.narratorService.narrator.setModel(item.model())
                        .setVoice(item.voice());
                Object preparation = item.narratorService.narrator.prepareNarration(item.text());
                if (preparation != null) {
                    outputQueue.put(new NarrationPreparedFragmentRecord(item, preparation));
                    handedOff = true;
                }
            } catch (InterruptedException e) {
                LOGGER.info("Interrupted while working on input queue");
                Thread.currentThread().interrupt();
                break;
            } catch (RuntimeException e) {
                // Log and keep the single worker alive for subsequent items
                LOGGER.error("Failed to prepare narration for \"{}\"", item.text(), e);
            } finally {
                if (!handedOff) {
                    // Dropped, filtered, or failed before Queue 2 -> release party here
                    decreaseWaitNo();
                    fireOnNarrated(item);
                }
            }
        }
    }

    private static void fireOnNarrated(NarrationPreparedFragmentRecord item) {
        if (item == null)
            return;
        fireOnNarrated(item.textFragment());
    }

    private static void fireOnNarrated(NarrationTextFragmentRecord item) {
        if (item == null)
            return;
        fireOnNarrated(item.onNarrated());
    }

    private static void fireOnNarrated(Runnable onNarrated) {
        if (onNarrated != null)
            new Thread(onNarrated).start();
    }

    private static void runLoopToCheckOutputQueue() {
        while (!Thread.currentThread().isInterrupted() && Thread.currentThread().equals(currentNarratorThreads.get("outputQueue"))) {
            NarrationPreparedFragmentRecord item = null;
            boolean completedNormally = false;
            try {
                // Blocks (sleeps) efficiently until an item is available
                item = outputQueue.take();
                item.textFragment.narratorService.narrator.narrate(item.preparation, tempo);
            } catch (InterruptedException e) {
                LOGGER.info("Interrupted while working on output queue");
                Thread.currentThread().interrupt();
                break;
            } catch (RuntimeException e) {
                // Log and keep the single worker alive for subsequent items
                LOGGER.error("Failed to narrate \"{}\"", item == null ? "null" : item.textFragment.text(), e);
            } finally {
                if (item != null) {
                    decreaseWaitNo();
                }
                fireOnNarrated(item);
            }
        }
    }

    public static void initialize(Properties properties) {
        if (properties.equals(NarratorService.properties))
            return;
        NarratorService.properties.putAll(properties);
        instances.clear();
    }

    /**
     * Blocks until all currently queued and in-flight items have finished.
     */
    public static void awaitIdle() {
        int phase = pipelineInFlight.getPhase();
        if (pipelineInFlight.getUnarrivedParties() > 0) {
            pipelineInFlight.awaitAdvance(phase);
        }
    }

    /**
     * Blocks up to the given timeout until idle; returns true if idle, false on timeout.
     */
    public static boolean awaitIdle(long timeout, TimeUnit unit) throws InterruptedException, TimeoutException {
        int phase = pipelineInFlight.getPhase();
        if (pipelineInFlight.getUnarrivedParties() > 0) {
            pipelineInFlight.awaitAdvanceInterruptibly(phase, timeout, unit);
        }
        return true;
    }

    static void increaseWaitNo() {
        if (pipelineInFlight.getPhase() < 0)
            pipelineInFlight = new Phaser(0);
        pipelineInFlight.register();
        LOGGER.debug("Increase Pipeline in flight: {}/{}", pipelineInFlight.getPhase(), pipelineInFlight.getUnarrivedParties());
    }

    static void decreaseWaitNo() {
        if (pipelineInFlight.getUnarrivedParties() > 0) {
            pipelineInFlight.arriveAndDeregister();
            LOGGER.debug("Decrease Pipeline in flight: {}/{}", pipelineInFlight.getPhase(), pipelineInFlight.getUnarrivedParties());
        } else {
            LOGGER.debug("Already at end of Pipeline in flight: {}/{}", pipelineInFlight.getPhase(), pipelineInFlight.getUnarrivedParties());
        }
    }

    public static void setTempo(float tempo) {
        NarratorService.tempo = tempo;
    }

    public static void cancelAllNarrations() {
        ExecutorService oldInputExecutor = null;
        ExecutorService oldOutputExecutor = null;
        synchronized (LOCK) {
            increaseWaitNo();
            oldInputExecutor = NarratorService.inputExecutor;
            oldOutputExecutor = NarratorService.outputExecutor;
            inputExecutor = null; // Or keep a non-null sentinel / guard reads
            outputExecutor = null;

            if (oldInputExecutor != null) {
                oldInputExecutor.shutdownNow(); // Attempts to interrupt active task; drops queued tasks
                try {
                    oldInputExecutor.awaitTermination(1, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    LOGGER.warn("Could not shutdown input executor", e);
                }
            }
            if (oldOutputExecutor != null) {
                oldOutputExecutor.shutdownNow();
                try {
                    oldOutputExecutor.awaitTermination(1, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    LOGGER.warn("Could not shutdown output executor", e);
                }
            }

            inputQueue.clear();
            outputQueue.clear();

            if (NarratorService.inputExecutor == null) {
                NarratorService.inputExecutor = Executors.newSingleThreadExecutor(daemonThreadFactory("inputQueue"));
                NarratorService.inputExecutor.submit(NarratorService::runLoopToCheckInputQueue);
            }
            if (NarratorService.outputExecutor == null) {
                NarratorService.outputExecutor = Executors.newSingleThreadExecutor(daemonThreadFactory("outputQueue"));
                NarratorService.outputExecutor.submit(NarratorService::runLoopToCheckOutputQueue);
            }
            while (pipelineInFlight.getUnarrivedParties() > 0) {
                decreaseWaitNo();
            }
        }
        awaitQuietly(oldInputExecutor, "inputExecutor");
        awaitQuietly(oldOutputExecutor, "outputExecutor");
    }

    private static void awaitQuietly(ExecutorService exec, String name) {
        if (exec == null) return;
        try {
            if (!exec.awaitTermination(20, TimeUnit.SECONDS)) {
                LOGGER.warn("{} did not terminate within timeout after shutdownNow()", name);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static boolean isNarrating() {
        return pipelineInFlight.getUnarrivedParties() > 0;
    }

    public static boolean narrate(@NotNull String product,
                                  @NotNull String model,
                                  @NotNull String voice,
                                  String text,
                                  Runnable onNarrated) {
        if (text == null || text.isBlank()) {
            return false;
        }
        Set<TtsProductEnum> supportedProducts = NarratorService.getSupportedProducts();
        if (supportedProducts.isEmpty()) {
            return false;
        }
        TtsProductEnum ttsProductEnum = supportedProducts.stream()
                .filter(x -> x.name().equalsIgnoreCase(product))
                .findFirst()
                .orElse(null);
        if (ttsProductEnum == null) {
            ttsProductEnum = supportedProducts.stream().findFirst().orElse(null);
        }
        NarratorService curNarratorService = getInstance(ttsProductEnum);
        ITextNarrator tmpNarrator = curNarratorService.getNarrator();
        NarratorModelRecord modelByName = tmpNarrator.findModelByName(model);
        tmpNarrator.setModel(modelByName);
        SpeakerVoiceRecord voiceByName = tmpNarrator.findVoiceByName(voice);
        tmpNarrator.setVoice(voiceByName);
        curNarratorService.narrate(modelByName, voiceByName, text, onNarrated);
        return true;
    }

    public ITextNarrator getNarrator() {
        return narrator;
    }

    public void narrate(@NotNull NarratorModelRecord model,
                        @NotNull SpeakerVoiceRecord voice,
                        String text,
                        Runnable onNarrated) {
        if (text == null || text.isBlank())
            return;
        Objects.requireNonNull(model);
        Objects.requireNonNull(voice);
        increaseWaitNo();
        try {
            List<String> strings = StringHelper.splitSentences(text, narrator.getVoice().language());
            for (int i = 0; i < strings.size(); i++) {
                String sentence = strings.get(i);
                try {
                    // only call back onNarrated if this is the last sentence
                    inputQueue.add(new NarrationTextFragmentRecord(this, model, voice, sentence, (i == strings.size() - 1) ? onNarrated : null));
                    increaseWaitNo();
                } catch (Exception e) {
                    decreaseWaitNo();
                    throw new RuntimeException(e);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            decreaseWaitNo();
        }
    }

    private record NarrationTextFragmentRecord(@NotNull NarratorService narratorService,
                                               @NotNull NarratorModelRecord model,
                                               @NotNull SpeakerVoiceRecord voice,
                                               @NotNull String text,
                                               Runnable onNarrated) {
        public NarrationTextFragmentRecord {
            Objects.requireNonNull(narratorService);
            Objects.requireNonNull(model);
            Objects.requireNonNull(voice);
            Objects.requireNonNull(text);
        }
    }

    private record NarrationPreparedFragmentRecord(@NotNull NarrationTextFragmentRecord textFragment,
                                                   Object preparation) {
        public NarrationPreparedFragmentRecord {
            Objects.requireNonNull(textFragment);
        }
    }
}
