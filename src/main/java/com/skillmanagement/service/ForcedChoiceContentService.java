package com.skillmanagement.service;

import com.skillmanagement.dto.ForcedChoiceItem;
import com.skillmanagement.dto.ForcedChoiceOption;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class ForcedChoiceContentService {

    public List<ForcedChoiceItem> getForcedChoiceItems() {
        return Arrays.asList(
                new ForcedChoiceItem(1,
                        "Wählen Sie die Aussage, die AM EHESTEN auf Sie zutrifft:",
                        Arrays.asList(
                                new ForcedChoiceOption("A", "Ich arbeite gerne in strukturierten Prozessen"),
                                new ForcedChoiceOption("B", "Ich bevorzuge flexible, spontane Arbeitsweise"),
                                new ForcedChoiceOption("C", "Ich plane meine Arbeit detailliert im Voraus"),
                                new ForcedChoiceOption("D", "Ich reagiere gut auf unerwartete Änderungen")
                        ),
                        "Wählen Sie die Aussage, die AM WENIGSTEN auf Sie zutrifft:",
                        "teamwork"
                ),

                new ForcedChoiceItem(2,
                        "Wählen Sie die Aussage, die AM EHESTEN auf Sie zutrifft:",
                        Arrays.asList(
                                new ForcedChoiceOption("A", "Ich teile meine Ideen gerne mit dem Team"),
                                new ForcedChoiceOption("B", "Ich arbeite Konzepte lieber erst alleine aus"),
                                new ForcedChoiceOption("C", "Ich hole mir frühzeitig Feedback ein"),
                                new ForcedChoiceOption("D", "Ich präsentiere nur fertige Lösungen")
                        ),
                        "Wählen Sie die Aussage, die AM WENIGSTEN auf Sie zutrifft:",
                        "communication"
                ),

                new ForcedChoiceItem(3,
                        "Wählen Sie die Aussage, die AM EHESTEN auf Sie zutrifft:",
                        Arrays.asList(
                                new ForcedChoiceOption("A", "Ich motiviere andere durch mein Vorbild"),
                                new ForcedChoiceOption("B", "Ich unterstütze Kollegen bei Herausforderungen"),
                                new ForcedChoiceOption("C", "Ich übernehme gerne Verantwortung für Ergebnisse"),
                                new ForcedChoiceOption("D", "Ich koordiniere gerne Teamaktivitäten")
                        ),
                        "Wählen Sie die Aussage, die AM WENIGSTEN auf Sie zutrifft:",
                        "leadership"
                ),

                new ForcedChoiceItem(4,
                        "Wählen Sie die Aussage, die AM EHESTEN auf Sie zutrifft:",
                        Arrays.asList(
                                new ForcedChoiceOption("A", "Ich analysiere Probleme systematisch"),
                                new ForcedChoiceOption("B", "Ich finde kreative, unkonventionelle Lösungen"),
                                new ForcedChoiceOption("C", "Ich nutze bewährte Best Practices"),
                                new ForcedChoiceOption("D", "Ich experimentiere gerne mit neuen Ansätzen")
                        ),
                        "Wählen Sie die Aussage, die AM WENIGSTEN auf Sie zutrifft:",
                        "problemSolving"
                ),

                new ForcedChoiceItem(5,
                        "Wählen Sie die Aussage, die AM EHESTEN auf Sie zutrifft:",
                        Arrays.asList(
                                new ForcedChoiceOption("A", "Ich dokumentiere meine Arbeit sorgfältig"),
                                new ForcedChoiceOption("B", "Ich fokussiere mich auf schnelle Umsetzung"),
                                new ForcedChoiceOption("C", "Ich achte auf Code-Qualität und Standards"),
                                new ForcedChoiceOption("D", "Ich priorisiere funktionierende Lösungen")
                        ),
                        "Wählen Sie die Aussage, die AM WENIGSTEN auf Sie zutrifft:",
                        "technical"
                )
        );
    }
}