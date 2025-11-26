package uk.ac.kent.imogenegaservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import uk.ac.kent.GA.GABuilder;
import uk.ac.kent.GA.GAFactory;
import uk.ac.kent.GA.GeneticAlgorithm;
import uk.ac.kent.GA.crossover.CrossoverFunction;
import uk.ac.kent.GA.fitness.FitnessFunction;
import uk.ac.kent.GA.fitness.adjustment.NormalisationAdjustment;
import uk.ac.kent.GA.mutation.MutationFunction;
import uk.ac.kent.GA.selection.SelectionFunction;
import uk.ac.kent.gen.BitMapImage;
import uk.ac.kent.gen.IndividualImage;
import uk.ac.kent.gen.GenerationFunction;
import uk.ac.kent.imogenegaservice.model.GAStartRequest;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static uk.ac.kent.GA.GAFactory.createFitnessFunction;
@Slf4j
@Service
@RequiredArgsConstructor
public class GAService {
    private final RedisTemplate<String, Object> redisTemplate;
    private static final String SESSION_PREFIX = "ga:session:";
    private static final long SESSION_TIMEOUT = 2; // hours

    /**
     * Starts a new GA session with the provided configuration.
     *
     * @param request the GA configuration parameters
     * @return a unique session ID for the new GA session
     */
    public String startSession(GAStartRequest request) {
        int height = request.getHeight() != null ? request.getHeight() : 100;
        int width = request.getWidth() != null ? request.getWidth() : 133;
        int populationSize = request.getPopulationSize() != null ? request.getPopulationSize() : 1000;
        int elite = request.getElite() != null ? request.getElite() : 30;
        int regeneration = request.getRegeneration() != null ? request.getRegeneration() : 50;
        log.info("Starting GA session with dimensions {}x{}, population: {}", height, width, populationSize);
        GenerationFunction genFunc = GAFactory.createGenerationFunction(request.getGenerationFunction());
        FitnessFunction fitFunc = createFitnessFunction(
                request.getFitnessFunction(),
                request.getFitnessFunctionImagePath(),
                height,
                width
        );
        SelectionFunction selFunc = GAFactory.createSelectionFunction(request.getSelectionFunction());
        CrossoverFunction crossFunc = GAFactory.createCrossoverFunction(request.getCrossoverFunction(), fitFunc);
        MutationFunction mutFunc = GAFactory.createMutationFunction(request.getMutationFunction(), fitFunc);

        GABuilder builder = new GABuilder();
        builder.setImageHeight(height);
        builder.setImageWidth(width);
        builder.setPopulationSize(populationSize);
        builder.setElite(elite);
        builder.setRegeneration(regeneration);
        builder.setGenerationFunction(genFunc);
        builder.setFitnessFunction(fitFunc);
        builder.setSelectionFunction(selFunc);
        builder.setCrossoverFunction(crossFunc);
        builder.setMutationFunction(mutFunc);
        builder.setFitnessAdjustment(new NormalisationAdjustment());

        GeneticAlgorithm ga = builder.build();
        String sessionID = UUID.randomUUID().toString();

        String key = SESSION_PREFIX + sessionID;
        redisTemplate.opsForValue().set(key, ga, SESSION_TIMEOUT, TimeUnit.HOURS);
        log.info("GA session {} created and stored in Redis", sessionID);
        return sessionID;
    }

    /**
     * Executes one generation step for the specified session.
     *
     * @param sessionID the session identifier
     * @return the RGB array of the best image in the current generation
     * @throws IllegalArgumentException if the session ID is not found
     */
    public int[][][] nextGeneration(String sessionID) {
        String key = SESSION_PREFIX + sessionID;
        GeneticAlgorithm ga = (GeneticAlgorithm) redisTemplate.opsForValue().get(key);
        if (ga == null) {
            log.error("GA session not found: {}", sessionID);
            throw new IllegalArgumentException("GA session not found: " + sessionID);
        }
        log.debug("Executing GA step for session: {}", sessionID);
        ga.gaStep();
        BitMapImage bestImage = ga.best.getLast().getImage();

        // Update session in Redis with fresh TTL
        redisTemplate.opsForValue().set(key, ga, SESSION_TIMEOUT, TimeUnit.HOURS);
        log.debug("GA step completed for session: {}, best fitness: {}",
                sessionID, ga.best.getLast().getFitness());
        // Use the new history API to get the latest generation snapshot (defensive copy)
        IndividualImage latest = ga.getLatest();
        if (latest == null) {
            return null; // or throw depending on desired semantics
        }
        BitMapImage bestImage = latest.getImage();
        return bestImage.getRgb();
    }

    /**
     * Stops and removes a GA session.
     *
     * @param sessionID the session identifier
     * @return true if the session was removed, false if it wasn't found
     */
    public boolean stopSession(String sessionID) {
        String key = SESSION_PREFIX + sessionID;
        Boolean deleted = redisTemplate.delete(key);
        log.info("GA session {} stopped: {}", sessionID, deleted != null && deleted);
        return Boolean.TRUE.equals(deleted);
    }
}
