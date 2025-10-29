package com.biit.datatide.core.cadt;

/*-
 * #%L
 * BiiT Data Tide Server (Core)
 * %%
 * Copyright (C) 2022 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.SortedMap;
import java.util.TreeMap;

public final class CadtValues {

    private static final int WEIGHT_COMPETENCE_FROM_SELECTED_ARCHETYPE = 8;
    private static final int WEIGHT_COMPETENCE_FROM_BALANCE = 3;
    private static final int WEIGHT_COMPETENCE_FROM_UNSELECTED_ARCHETYPE = 1;

    private static final List<Archetype> INSPIRATION_CARDS = Arrays.asList(Archetype.RECEPTIVE, Archetype.INNOVATOR, Archetype.VISIONARY, Archetype.STRATEGIST);
    private static final List<Archetype> STRUCTURE_CARDS = Arrays.asList(Archetype.BANKER, Archetype.TRADESMAN, Archetype.LEADER, Archetype.SCIENTIST);
    private static final List<Competence> INSPIRATION_COMPETENCES = INSPIRATION_CARDS.stream().map(Archetype::getCompetences).flatMap(List::stream).toList();
    private static final List<Competence> STRUCTURE_COMPETENCES = STRUCTURE_CARDS.stream().map(Archetype::getCompetences).flatMap(List::stream).toList();

    public static final SecureRandom RANDOM = new SecureRandom();

    private final List<Archetype> inspirationArchetypes;
    private final List<Archetype> structureArchetypes;
    private final List<Archetype> selectedInspirationArchetypes;
    private final List<Archetype> selectedStructureArchetypes;

    private TreeMap<Integer, Competence> competenceProbability;

    public CadtValues() {
        inspirationArchetypes = new ArrayList<>(CadtValues.INSPIRATION_CARDS);
        structureArchetypes = new ArrayList<>(CadtValues.STRUCTURE_CARDS);
        selectedInspirationArchetypes = new ArrayList<>();
        selectedStructureArchetypes = new ArrayList<>();
    }

    public Archetype drawInspirationCard() {
        final int selectedCard = RANDOM.nextInt(inspirationArchetypes.size());
        try {
            return inspirationArchetypes.get(selectedCard);
        } finally {
            selectedInspirationArchetypes.add(inspirationArchetypes.remove(selectedCard));
        }
    }

    public Archetype drawStructureCard() {
        final int selectedCard = RANDOM.nextInt(structureArchetypes.size());
        try {
            return structureArchetypes.get(selectedCard);
        } finally {
            selectedStructureArchetypes.add(structureArchetypes.remove(selectedCard));
        }
    }

    private void assignCompetenceWeight() {
        competenceProbability = new TreeMap<>();

        int count = 0;
        for (Competence competence : Competence.values()) {
            if ((!selectedInspirationArchetypes.isEmpty() && selectedInspirationArchetypes.get(0).getCompetences().contains(competence))
                    || (selectedInspirationArchetypes.size() > 2 && selectedInspirationArchetypes.get(1).getCompetences().contains(competence))
                    || ((!selectedStructureArchetypes.isEmpty() && selectedStructureArchetypes.get(0).getCompetences().contains(competence))
                    || (selectedStructureArchetypes.size() > 2 && selectedStructureArchetypes.get(1).getCompetences().contains(competence)))) {
                count += WEIGHT_COMPETENCE_FROM_SELECTED_ARCHETYPE;
                competenceProbability.put(count, competence);
            } else if (!INSPIRATION_COMPETENCES.contains(competence) && !STRUCTURE_COMPETENCES.contains(competence)) {
                count += WEIGHT_COMPETENCE_FROM_BALANCE;
                competenceProbability.put(count, competence);
            } else {
                count += WEIGHT_COMPETENCE_FROM_UNSELECTED_ARCHETYPE;
                competenceProbability.put(count, competence);
            }
        }
    }


    public List<Competence> selectCompetence(int numberToSelect) {
        if (competenceProbability == null) {
            assignCompetenceWeight();
        }
        final List<Competence> selectedCompetences = new ArrayList<>();
        while (selectedCompetences.size() < numberToSelect) {
            final Competence competence = selectCompetenceByWeight();
            competenceProbability.entrySet().removeIf(entry -> entry.getValue() == competence);
            selectedCompetences.add(competence);
        }
        return selectedCompetences;
    }


    private Competence selectCompetenceByWeight() {
        if (competenceProbability == null || competenceProbability.isEmpty()) {
            return null;
        }
        final int value = RANDOM.nextInt(getTotalWeight()) + 1;
        final SortedMap<Integer, Competence> view = competenceProbability.headMap(value, true);

        Competence selectedElement;
        try {
            selectedElement = view.get(view.lastKey());
        } catch (NoSuchElementException nse) {
            // If weight of first element is greater than 1, it is possible that
            // the value is less that the first element weight. That means that
            // 'view' would be empty launching a NoSuchElementException. Select
            // the first one by default.
            selectedElement = competenceProbability.values().iterator().next();
        }
        return selectedElement;
    }

    private Integer getTotalWeight() {
        try {
            return competenceProbability.lastKey();
        } catch (NoSuchElementException nse) {
            return 0;
        }
    }
}
