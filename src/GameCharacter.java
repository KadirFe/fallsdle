import java.util.List;

public record GameCharacter(
        String name,
        String gender,
        String species,
        String age,
        List<String> affiliations,
        String alignment,
        int debut) {

    public int season() {
        return debut <= 20 ? 1 : 2;
    }

    public String debutLabel() {
        return debut <= 20 ? "S1E" + debut : "S2E" + (debut - 20);
    }

    public String debutTitle() {
        return CharacterData.EPISODES[debut - 1];
    }

    @Override
    public String toString() {
        return name;
    }
}