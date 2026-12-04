package com.example.revolution.client;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public final class TechnicalRuneTooltipContentTest {
    @Test
    void existingTechnicalTooltipFacadeReadsNewQualitativeContract() {
        assertEquals("Коллекция 06 / Руна 26", TechnicalRuneTooltipContent.name(5, 25));
        // C02 slot 24 is delayed DECAY; C06 slot 20 is god-buff duration, not legacy delayed BURNING.
        List<String> delayed = TechnicalRuneTooltipContent.lines(1, 23, 4, 0);
        assertTrue(delayed.stream().anyMatch(line -> line.contains("Мифическая")));
        assertTrue(delayed.stream().anyMatch(line -> line.contains("Отложенный дополнительный урон — разложение")));
        List<String> duration = TechnicalRuneTooltipContent.lines(5, 19, 3, 0);
        assertTrue(duration.stream().anyMatch(line -> line.contains("Длительность баффов богов")));
    }

    @Test
    void pendingPetXpIsNotMisrepresentedAsAlreadyWorking() {
        // C07 slot 1 has resource bonus plus Pet XP.
        List<String> pet = TechnicalRuneTooltipContent.lines(6, 0, 3, 0);
        assertTrue(pet.stream().anyMatch(line -> line.contains("Опыт питомца")));
        assertTrue(pet.stream().anyMatch(line -> line.contains("не действует")));
    }
}
