import uk.ac.kent.GA.GeneticAlgorithm;
import uk.ac.kent.gen.IndividualImage;
import uk.ac.kent.GA.GABuilder;
import uk.ac.kent.gen.BitMapImage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GAResultNavigationTest {

    @Test
    public void historySizeIncreasesAfterGaStep() {
        GABuilder builder = new GABuilder();
        builder.setImageHeight(4);
        builder.setImageWidth(4);
        builder.setPopulationSize(8);
        builder.setElite(1);
        builder.setRegeneration(1);
        GeneticAlgorithm ga = builder.build();

        assertEquals(0, ga.history.size());
        ga.gaStep();
        assertEquals(1, ga.history.size());
        ga.gaStep();
        assertEquals(2, ga.history.size());
    }

    @Test
    public void getBestAtReturnsDefensiveCopy() {
        GABuilder builder = new GABuilder();
        builder.setImageHeight(3);
        builder.setImageWidth(3);
        builder.setPopulationSize(6);
        builder.setElite(1);
        builder.setRegeneration(1);
        GeneticAlgorithm ga = builder.build();

        ga.gaStep();
        assertEquals(1, ga.history.size());

        IndividualImage first = ga.history.getAt(0);
        assertNotNull(first);
        BitMapImage bmp = first.getImage();
        assertNotNull(bmp);

        int orig = bmp.getRgb()[0][0][0];
        bmp.setPixel(0, 0, (orig + 1) % 256, 5, 6);

        IndividualImage again = ga.history.getAt(0);
        assertNotNull(again);
        int later = again.getImage().getRgb()[0][0][0];
        assertEquals(orig, later, "Stored snapshot must not be affected by modifications to returned copy");
    }

    @Test
    public void maxHistorySizeTrimsOldest() {
        GABuilder builder = new GABuilder();
        builder.setImageHeight(3);
        builder.setImageWidth(3);
        builder.setPopulationSize(6);
        builder.setElite(1);
        builder.setRegeneration(1);
        GeneticAlgorithm ga = builder.build();

        ga.history.setMaxSize(2);
        for (int i = 0; i < 5; i++) ga.gaStep();
        assertEquals(2, ga.history.size());
    }

    @Test
    public void getBestAtInvalidIndexReturnsNull() {
        GABuilder builder = new GABuilder();
        builder.setImageHeight(3);
        builder.setImageWidth(3);
        builder.setPopulationSize(6);
        builder.setElite(1);
        builder.setRegeneration(1);
        GeneticAlgorithm ga = builder.build();

        ga.gaStep();
        assertNull(ga.history.getAt(-1));
        assertNull(ga.history.getAt(5));
    }
}
