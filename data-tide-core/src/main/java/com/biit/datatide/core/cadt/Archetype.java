package com.biit.datatide.core.cadt;

import java.util.Arrays;
import java.util.List;

public enum Archetype {
    RECEPTIVE(Competence.INTERPERSONAL_SENSITIVITY, Competence.MULTICULTURAL_SENSITIVITY),
    INNOVATOR(Competence.COOPERATION, Competence.INNOVATION),
    VISIONARY(Competence.PERSUASIVENESS, Competence.FUTURE),
    STRATEGIST(Competence.JUDGEMENT, Competence.DECISIVENESS),
    BANKER(Competence.BUSINESS_MINDED, Competence.TENACITY),
    TRADESMAN(Competence.COMMUNICATION_SKILLS, Competence.CLIENT_ORIENTED),
    LEADER(Competence.LEADERSHIP, Competence.INDEPENDENCE),
    SCIENTIST(Competence.PLANIFICATION, Competence.PROBLEM_ANALYSIS);

    private final List<Competence> competences;

    Archetype(Competence... competences) {
        this.competences = Arrays.asList(competences);
    }

    public List<Competence> getCompetences() {
        return competences;
    }
}
