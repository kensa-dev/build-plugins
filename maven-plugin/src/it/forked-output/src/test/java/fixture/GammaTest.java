package fixture;

import dev.kensa.Action;
import dev.kensa.GivensContext;
import dev.kensa.junit.KensaTest;
import org.junit.jupiter.api.Test;

public class GammaTest implements KensaTest {

    @Test
    void passes() {
        given(nothing());
    }

    private Action<GivensContext> nothing() {
        return context -> {
        };
    }
}
