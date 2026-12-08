package com.handana.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.handana.TestData;
import com.handana.data.content.DialogueBank;

import org.junit.jupiter.api.Test;

import java.util.List;

class DialogueBankTest {
    private final DialogueBank bank = TestData.get().getDialogue();

    @Test
    void idgafGetsADifferentPlazaLine() {
        List<String> panels = bank.getArrival("IDGAF");
        String plaza = panels.get(panels.size() - 1);
        assertTrue(plaza.contains("hindi mo nga pala sila maiintindihan. Bahala ka na."));
        assertFalse(plaza.contains("Magtanong ka muna"));
    }

    @Test
    void everyoneElseKeepsTheNormalPlazaLine() {
        for (String key :
                List.of(
                        "BASE_GUY",
                        "PROCRASTINATOR",
                        "PERFECTIONIST",
                        "EFFICIENT",
                        "PEOPLE_PLEASER")) {
            List<String> panels = bank.getArrival(key);
            assertTrue(panels.get(panels.size() - 1).contains("Magtanong ka muna"), key);
        }
    }

    @Test
    void idgafKeepsTheSamePanelCountAndTheBusStopPanelAndMamasFirstLine() {
        List<String> idgaf = bank.getArrival("IDGAF");
        List<String> normal = bank.getArrival("BASE_GUY");
        assertEquals(normal.size(), idgaf.size());
        assertEquals(normal.get(0), idgaf.get(0));
        assertTrue(idgaf.get(1).contains("Nak! Mabuti at nakauwi ka na."));
    }

    @Test
    void missingIdgafDataFallsBackToTheNormalPanels() {
        DialogueBank empty = DialogueBank.empty();
        assertTrue(empty.getArrival("IDGAF").isEmpty());
    }
}
