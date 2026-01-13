package com.skillmanagement.service;

import com.skillmanagement.dto.SJTItem;
import com.skillmanagement.dto.SJTOption;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class SJTContentService {

    public List<SJTItem> getSJTItems() {
        return Arrays.asList(
                new SJTItem(1,
                        "Ein Teammitglied liefert wiederholt Arbeit zu spät ab, was das gesamte Projekt verzögert. Wie gehen Sie vor?",
                        Arrays.asList(
                                new SJTOption("A", "Ich spreche das Problem direkt in der nächsten Team-Besprechung an"),
                                new SJTOption("B", "Ich vereinbare ein vertrauliches Einzelgespräch, um die Gründe zu verstehen"),
                                new SJTOption("C", "Ich informiere sofort den Vorgesetzten über das Problem"),
                                new SJTOption("D", "Ich übernehme die Aufgaben selbst, um Verzögerungen zu vermeiden")
                        ),
                        "B"
                ),

                new SJTItem(2,
                        "Sie erhalten zwei dringende Anfragen gleichzeitig - eine vom Kunden und eine vom Management. Wie priorisieren Sie?",
                        Arrays.asList(
                                new SJTOption("A", "Ich bearbeite zuerst die Management-Anfrage, da diese intern wichtiger ist"),
                                new SJTOption("B", "Ich bearbeite zuerst die Kunden-Anfrage, um externe Zufriedenheit zu gewährleisten"),
                                new SJTOption("C", "Ich analysiere den Kontext beider Anfragen und priorisiere nach Auswirkung"),
                                new SJTOption("D", "Ich delegiere eine der Anfragen an einen Kollegen")
                        ),
                        "C"
                ),

                new SJTItem(3,
                        "Ein Kollege kritisiert Ihre Arbeit in einer öffentlichen E-Mail an das gesamte Team. Wie reagieren Sie?",
                        Arrays.asList(
                                new SJTOption("A", "Ich antworte öffentlich und verteidige meine Arbeit mit Fakten"),
                                new SJTOption("B", "Ich ignoriere die E-Mail und konzentriere mich auf meine Arbeit"),
                                new SJTOption("C", "Ich kontaktiere den Kollegen privat, um das Feedback konstruktiv zu besprechen"),
                                new SJTOption("D", "Ich eskaliere das Verhalten an den Vorgesetzten")
                        ),
                        "C"
                ),

                new SJTItem(4,
                        "Sie entdecken einen kritischen Fehler in einem System, das bereits in Produktion ist. Was tun Sie zuerst?",
                        Arrays.asList(
                                new SJTOption("A", "Ich behebe den Fehler sofort, ohne Zeit zu verlieren"),
                                new SJTOption("B", "Ich informiere das Team und koordiniere einen Hot-Fix"),
                                new SJTOption("C", "Ich dokumentiere den Fehler detailliert für die nächste Sprint-Planung"),
                                new SJTOption("D", "Ich warte auf Anweisungen vom Team-Lead")
                        ),
                        "B"
                ),

                new SJTItem(5,
                        "Ihr Team muss zwischen zwei technischen Lösungen entscheiden. Sie bevorzugen Lösung A, die Mehrheit Lösung B. Wie verhalten Sie sich?",
                        Arrays.asList(
                                new SJTOption("A", "Ich setze meine Lösung durch, da ich technisch am kompetentesten bin"),
                                new SJTOption("B", "Ich akzeptiere die Mehrheitsentscheidung ohne weitere Diskussion"),
                                new SJTOption("C", "Ich präsentiere meine Argumente nochmal, akzeptiere aber dann die Team-Entscheidung"),
                                new SJTOption("D", "Ich eskaliere die Entscheidung an das Management")
                        ),
                        "C"
                ),

                new SJTItem(6,
                        "Sie werden gebeten, eine Präsentation zu einem Thema zu halten, in dem Sie sich nicht sehr sicher fühlen. Was tun Sie?",
                        Arrays.asList(
                                new SJTOption("A", "Ich lehne die Anfrage ab und schlage einen Experten vor"),
                                new SJTOption("B", "Ich bereite mich intensiv vor und hole mir Feedback von Experten"),
                                new SJTOption("C", "Ich halte die Präsentation wie angefordert und lerne dabei"),
                                new SJTOption("D", "Ich bitte um Verschiebung, bis ich mich sicherer fühle")
                        ),
                        "B"
                ),

                new SJTItem(7,
                        "Ein wichtiger Stakeholder ändert kurz vor einem Release die Anforderungen grundlegend. Wie gehen Sie vor?",
                        Arrays.asList(
                                new SJTOption("A", "Ich lehne die Änderungen ab, da das Release-Datum feststeht"),
                                new SJTOption("B", "Ich implementiere die Änderungen sofort, um den Stakeholder zufriedenzustellen"),
                                new SJTOption("C", "Ich analysiere die Auswirkungen und präsentiere Optionen (Verschiebung oder reduzierter Scope)"),
                                new SJTOption("D", "Ich frage das Management, wie ich vorgehen soll")
                        ),
                        "C"
                ),

                new SJTItem(8,
                        "Sie bemerken, dass ein Kollege regelmäßig überlastet ist und Hilfe brauchen könnte. Was tun Sie?",
                        Arrays.asList(
                                new SJTOption("A", "Ich biete proaktiv meine Unterstützung an"),
                                new SJTOption("B", "Ich warte, bis der Kollege mich um Hilfe bittet"),
                                new SJTOption("C", "Ich informiere den Vorgesetzten über meine Beobachtung"),
                                new SJTOption("D", "Ich konzentriere mich auf meine eigenen Aufgaben")
                        ),
                        "A"
                ),

                new SJTItem(9,
                        "Ihr Team hat unterschiedliche Meinungen über den besten Entwicklungs-Ansatz für ein Feature. Wie moderieren Sie?",
                        Arrays.asList(
                                new SJTOption("A", "Ich entscheide selbst basierend auf meiner Erfahrung"),
                                new SJTOption("B", "Ich lasse das Team abstimmen und folge der Mehrheit"),
                                new SJTOption("C", "Ich moderiere eine Diskussion mit Pros/Cons und strebe Konsens an"),
                                new SJTOption("D", "Ich lasse jeden Entwickler seinen bevorzugten Ansatz wählen")
                        ),
                        "C"
                ),

                new SJTItem(10,
                        "Sie erhalten Feedback, dass Ihre Kommunikation manchmal zu technisch für nicht-technische Stakeholder ist. Wie reagieren Sie?",
                        Arrays.asList(
                                new SJTOption("A", "Ich erkläre, dass technische Genauigkeit wichtig ist"),
                                new SJTOption("B", "Ich frage nach konkreten Beispielen und passe meinen Stil an"),
                                new SJTOption("C", "Ich bitte Stakeholder, sich mehr technisches Wissen anzueignen"),
                                new SJTOption("D", "Ich lasse zukünftig einen Kollegen mit den Stakeholdern kommunizieren")
                        ),
                        "B"
                )
        );
    }

    public String getCorrectAnswer(Integer itemId) {
        return getSJTItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .map(SJTItem::getCorrectAnswer)
                .orElse(null);
    }
}