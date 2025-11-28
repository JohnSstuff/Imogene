package uk.ac.kent.imogenegaservice.model;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
/**
 * Request object used to start a new GA (Genetic Algorithm) session.
 * <p>
 * Contains configuration parameters for generating the initial population,
 * specifying the GA functions, and setting image dimensions.
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GAStartRequest {
    @NotNull
    @Min(1)
    private Integer height = 100;

    @NotNull
    @Min(1)
    private Integer width = 133;

    @NotNull
    @Min(1)
    private Integer populationSize = 1000;

    @NotNull
    @Min(0)
    private Integer elite = 30;

    @NotNull
    @Min(0)
    private Integer regeneration = 50;

    @NotNull
    private String generationFunction;

    @NotNull
    private String fitnessFunction;

    private String fitnessFunctionImagePath;
    private String selectionFunction;
    private String crossoverFunction;
    private String mutationFunction;

}

