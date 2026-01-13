package com.skillmanagement.service;

import com.skillmanagement.dto.MicroTaskItem;
import com.skillmanagement.dto.MicroTaskOption;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class MicroTaskContentService {

    public List<MicroTaskItem> getMicroTaskItems() {
        return Arrays.asList(
                new MicroTaskItem(1,
                        "Logik-Aufgabe: Welche Zahl folgt in der Reihe? 2, 4, 8, 16, ...",
                        Arrays.asList(
                                new MicroTaskOption("A", "24"),
                                new MicroTaskOption("B", "32"),
                                new MicroTaskOption("C", "20"),
                                new MicroTaskOption("D", "28")
                        ),
                        "B",
                        "problemSolving"
                ),

                new MicroTaskItem(2,
                        "Code-Verständnis: Was gibt dieser Code aus? 'Hello'[1:4]",
                        Arrays.asList(
                                new MicroTaskOption("A", "ell"),
                                new MicroTaskOption("B", "Hello"),
                                new MicroTaskOption("C", "Hel"),
                                new MicroTaskOption("D", "ello")
                        ),
                        "A",
                        "technical"
                ),

                new MicroTaskItem(3,
                        "Daten-Analyse: Welcher Mittelwert? [10, 20, 30, 40, 50]",
                        Arrays.asList(
                                new MicroTaskOption("A", "25"),
                                new MicroTaskOption("B", "30"),
                                new MicroTaskOption("C", "35"),
                                new MicroTaskOption("D", "40")
                        ),
                        "B",
                        "dataAnalysis"
                ),

                new MicroTaskItem(4,
                        "Pattern Recognition: Welches Muster passt? X_X_X__",
                        Arrays.asList(
                                new MicroTaskOption("A", "X_X"),
                                new MicroTaskOption("B", "_XX"),
                                new MicroTaskOption("C", "XX_"),
                                new MicroTaskOption("D", "X__")
                        ),
                        "D",
                        "problemSolving"
                ),

                new MicroTaskItem(5,
                        "Debugging: Welcher Code-Fehler liegt vor? if (x = 5) { ... }",
                        Arrays.asList(
                                new MicroTaskOption("A", "Falsche Syntax"),
                                new MicroTaskOption("B", "= statt =="),
                                new MicroTaskOption("C", "Fehlende Klammer"),
                                new MicroTaskOption("D", "Kein Fehler")
                        ),
                        "B",
                        "technical"
                )
        );
    }
}