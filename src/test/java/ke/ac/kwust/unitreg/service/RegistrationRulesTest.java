package ke.ac.kwust.unitreg.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class RegistrationRulesTest {

    private List<String> selectionOf(int n) {
        List<String> s = new ArrayList<>();
        for (int i = 1; i <= n; i++) s.add("BIT" + (100 + i));
        return s;
    }

    @Test
    void tc1_addingNinthUnitIsRejected() {
        List<String> selected = selectionOf(8);
        RegistrationException ex = assertThrows(RegistrationException.class,
                () -> RegistrationRules.checkCanAdd(selected, "BIT 999"));
        assertEquals("You cannot register for more than 8 units.", ex.getMessage());
    }

    @Test
    void tc2_duplicateUnitIsRejected() {
        List<String> selected = new ArrayList<>(List.of("BIT2101", "BIT2102"));
        RegistrationException ex = assertThrows(RegistrationException.class,
                () -> RegistrationRules.checkCanAdd(selected, "bit 2101"));
        assertEquals("Unit BIT2101 is already selected.", ex.getMessage());
    }

    @Test
    void tc3_eighthUnitIsAccepted() {
        assertDoesNotThrow(() -> RegistrationRules.checkCanAdd(selectionOf(7), "BIT2108"));
    }

    @Test
    void tc4_maliciousCodeIsRejected() {
        RegistrationException ex = assertThrows(RegistrationException.class,
                () -> RegistrationRules.checkCanAdd(new ArrayList<>(), "BIT101' OR '1'='1"));
        assertEquals("Invalid unit code.", ex.getMessage());
    }

    @Test
    void tc5_emptySelectionCannotBeConfirmed() {
        assertThrows(RegistrationException.class,
                () -> RegistrationRules.checkCanConfirm(new ArrayList<>()));
    }
}
