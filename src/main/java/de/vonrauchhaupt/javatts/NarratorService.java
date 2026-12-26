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
    private static final Map<TtsProductEnum, NarratorService> instances = new EnumMap<>(TtsProductEnum.class);
    private static final BlockingQueue<NarrationTextFragmentRecord> inputQueue = new LinkedBlockingQueue<>();
    private static final BlockingQueue<NarrationPreparedFragmentRecord> outputQueue = new LinkedBlockingQueue<>();
    private static Phaser pipelineInFlight = new Phaser(0); // >0 keeps the phaser alive when idle
    private static ExecutorService outputExecutor = null;
    private static ExecutorService inputExecutor = null;
    private static float tempo = 1.0f;
    private final ITextNarrator narrator;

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
        if (NarratorService.inputExecutor == null) {
            NarratorService.inputExecutor = Executors.newSingleThreadExecutor(daemonThreadFactory());
            NarratorService.inputExecutor.submit(NarratorService::runLoopToCheckInputQueue);
        }
        if (NarratorService.outputExecutor == null) {
            NarratorService.outputExecutor = Executors.newSingleThreadExecutor(daemonThreadFactory());
            NarratorService.outputExecutor.submit(NarratorService::runLoopToCheckOutputQueue);
        }

        return instances.computeIfAbsent(product, NarratorService::new);
    }

    private static ThreadFactory daemonThreadFactory() {
        AtomicInteger counter = new AtomicInteger(1);
        return runnable -> {
            Thread thread = new Thread(runnable, "NarratorService-" + counter.getAndIncrement());
            thread.setDaemon(true);
            return thread;
        };
    }

    private static void runLoopToCheckInputQueue() {
        while (!Thread.currentThread().isInterrupted()) {

            // Blocks (sleeps) efficiently until an item is available
            try {
                NarrationTextFragmentRecord item = inputQueue.take();
                boolean handedOff = false;
                try {
                    Object preparation = item.narratorService.narrator.prepareNarration(item.text());
                    if (preparation != null) {
                        outputQueue.put(new NarrationPreparedFragmentRecord(item, preparation));
                        handedOff = true;
                    }

                } catch (RuntimeException e) {
                    // Log and keep the single worker alive for subsequent items
                    LOGGER.error("Failed to prepare narration for \"{}\"", item.text(), e);
                } finally {
                    if (!handedOff) {
                        // Dropped, filtered, or failed before Queue 2 -> release party here
                        decreaseWaitNo();
                    }
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private static void runLoopToCheckOutputQueue() {
        while (!Thread.currentThread().isInterrupted()) {
            NarrationPreparedFragmentRecord item = null;
            try {
                // Blocks (sleeps) efficiently until an item is available
                item = outputQueue.take();
                item.textFragment.narratorService.narrator.narrate(item.preparation, tempo);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (RuntimeException e) {
                // Log and keep the single worker alive for subsequent items
                LOGGER.error("Failed to narrate \"{}\"", item == null ? "null" : item.textFragment.text(), e);
            } finally {
                if (item != null)
                    decreaseWaitNo();
            }
        }
    }

    public static void initialize(Properties properties) {
        NarratorService.properties.putAll(properties);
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

    public ITextNarrator getNarrator() {
        return narrator;
    }

    public void narrate(String text) {
        if (text == null || text.isBlank())
            return;
        increaseWaitNo();
        try {
            List<String> strings = StringHelper.splitSentences(text, narrator.getVoice().language());
            for (String sentence : strings) {
                try {
                    inputQueue.add(new NarrationTextFragmentRecord(this, sentence));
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

    private record NarrationTextFragmentRecord(NarratorService narratorService, String text) {

    }

    private record NarrationPreparedFragmentRecord(NarrationTextFragmentRecord textFragment, Object preparation) {
    }
}
