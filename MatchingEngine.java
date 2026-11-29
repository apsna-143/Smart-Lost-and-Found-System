
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class MatchingEngine {

    // Stores a matching pair and its score
    public static class MatchResult {

        private LostItem lostItem;
        private FoundItem foundItem;
        private double score;

        public MatchResult(LostItem lostItem,
                           FoundItem foundItem,
                           double score) {

            this.lostItem = lostItem;
            this.foundItem = foundItem;
            this.score = score;
        }

        public LostItem getLostItem() {
            return lostItem;
        }

        public FoundItem getFoundItem() {
            return foundItem;
        }

        public double getScore() {
            return score;
        }

        public String getStatus() {

            if (score >= 80) {
                return "Strong Match";
            } else if (score >= 50) {
                return "Possible Match";
            }

            return "Low Match";
        }
    }

    // Calculate similarity between two text values
    private static double textSimilarity(String text1,
                                         String text2) {

        Set<String> words1 = getWords(text1);
        Set<String> words2 = getWords(text2);

        if (words1.isEmpty() || words2.isEmpty()) {
            return 0;
        }

        Set<String> common = new HashSet<>(words1);
        common.retainAll(words2);

        // Dice similarity coefficient
        return (2.0 * common.size() /
                (words1.size() + words2.size())) * 100;
    }

    // Convert text into individual words
    private static Set<String> getWords(String text) {

        Set<String> words = new HashSet<>();

        if (text == null) {
            return words;
        }

        String cleaned = text.toLowerCase(Locale.ROOT)
                             .replaceAll("[^a-z0-9]+", " ")
                             .trim();

        if (!cleaned.isEmpty()) {

            for (String word : cleaned.split("\\s+")) {
                words.add(word);
            }
        }

        return words;
    }

    // Compare category
    private static double categorySimilarity(
            String category1, String category2) {

        if (category1 == null || category2 == null) {
            return 0;
        }

        return category1.trim().equalsIgnoreCase(
                category2.trim()) ? 100 : 0;
    }

    // Calculate total matching score
    public static double calculateMatchScore(
            LostItem lost, FoundItem found) {

        double nameScore = textSimilarity(
                lost.getItemName(),
                found.getItemName());

        double categoryScore = categorySimilarity(
                lost.getCategory(),
                found.getCategory());

        double descriptionScore = textSimilarity(
                lost.getDescription(),
                found.getDescription());

        double locationScore = textSimilarity(
                lost.getLocation(),
                found.getLocation());

        double totalScore =
                (nameScore * 0.30) +
                (categoryScore * 0.25) +
                (descriptionScore * 0.25) +
                (locationScore * 0.20);

        return Math.round(totalScore * 100.0) / 100.0;
    }

    // Automatically find possible matches
    public static ArrayList<MatchResult> findMatches(
            ArrayList<LostItem> lostItems,
            ArrayList<FoundItem> foundItems) {

        ArrayList<MatchResult> results =
                new ArrayList<>();

        for (LostItem lost : lostItems) {

            for (FoundItem found : foundItems) {

                double score = calculateMatchScore(
                        lost, found);

                if (score >= 50) {

                    results.add(new MatchResult(
                            lost, found, score));
                }
            }
        }

        // Display highest matching score first
        results.sort(
                Comparator.comparingDouble(
                        MatchResult::getScore).reversed());

        return results;
    }
}
