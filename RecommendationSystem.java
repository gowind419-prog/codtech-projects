import java.util.*;

/**
 * RecommendationSystem
 * A pure-Java AI-based recommendation engine using User-Based Collaborative
 * Filtering
 * with Pearson Correlation Similarity. No external libraries required.
 *
 * Algorithm:
 * 1. Build a User-Item rating matrix from sample data.
 * 2. Compute Pearson Correlation similarity between target user and all others.
 * 3. For items the target user has NOT rated, predict a weighted-average rating
 * using the ratings of similar users.
 * 4. Rank predicted items and recommend the top-N.
 */
public class RecommendationSystem {

    // ---------- Sample Data ----------
    // Each entry: { userId, itemId, rating }
    private static final double[][] RATINGS_DATA = {
            { 1, 101, 5.0 }, { 1, 102, 3.0 }, { 1, 103, 2.5 },
            { 2, 101, 2.0 }, { 2, 102, 2.5 }, { 2, 103, 5.0 }, { 2, 104, 2.0 },
            { 3, 101, 2.5 }, { 3, 104, 4.0 }, { 3, 105, 4.5 }, { 3, 107, 5.0 },
            { 4, 101, 5.0 }, { 4, 103, 3.0 }, { 4, 104, 4.5 }, { 4, 106, 4.0 },
            { 5, 102, 4.0 }, { 5, 103, 3.5 }, { 5, 105, 4.0 }, { 5, 106, 3.0 }
    };

    // Item catalog for display purposes
    private static final Map<Integer, String> ITEM_NAMES = new LinkedHashMap<>();
    static {
        ITEM_NAMES.put(101, "Wireless Headphones");
        ITEM_NAMES.put(102, "Bluetooth Speaker");
        ITEM_NAMES.put(103, "Smartphone Stand");
        ITEM_NAMES.put(104, "USB-C Hub");
        ITEM_NAMES.put(105, "Mechanical Keyboard");
        ITEM_NAMES.put(106, "Webcam HD");
        ITEM_NAMES.put(107, "LED Desk Lamp");
    }

    // ---------- Data Structures ----------
    // userRatings: userId -> { itemId -> rating }
    private static Map<Integer, Map<Integer, Double>> userRatings = new HashMap<>();
    private static Set<Integer> allItems = new TreeSet<>();

    public static void main(String[] args) {
        // 1. Load sample data into the rating matrix
        loadData();

        int targetUser = 1;
        int topN = 3;

        System.out.println("==============================================");
        System.out.println("   AI-BASED RECOMMENDATION SYSTEM");
        System.out.println("   Collaborative Filtering (Pearson Correlation)");
        System.out.println("==============================================\n");

        // 2. Show existing ratings for the target user
        System.out.println("--- Ratings for User " + targetUser + " ---");
        Map<Integer, Double> targetRatings = userRatings.get(targetUser);
        if (targetRatings != null) {
            for (Map.Entry<Integer, Double> entry : targetRatings.entrySet()) {
                System.out.printf("  Item %d (%s) : %.1f%n",
                        entry.getKey(), ITEM_NAMES.getOrDefault(entry.getKey(), "Unknown"), entry.getValue());
            }
        }

        // 3. Compute similarity between target user and all other users
        System.out.println("\n--- User Similarity Scores (Pearson) ---");
        Map<Integer, Double> similarities = new HashMap<>();
        for (int otherUser : userRatings.keySet()) {
            if (otherUser == targetUser)
                continue;
            double sim = pearsonCorrelation(targetUser, otherUser);
            similarities.put(otherUser, sim);
            System.out.printf("  User %d <-> User %d : %+.4f%n", targetUser, otherUser, sim);
        }

        // 4. Predict ratings for items the target user has NOT rated
        System.out.println("\n--- Predicted Ratings for Unrated Items ---");
        List<double[]> predictions = new ArrayList<>(); // {itemId, predictedRating}

        for (int item : allItems) {
            if (targetRatings != null && targetRatings.containsKey(item))
                continue; // already rated

            double numerator = 0.0;
            double denominator = 0.0;

            for (Map.Entry<Integer, Double> simEntry : similarities.entrySet()) {
                int otherUser = simEntry.getKey();
                double sim = simEntry.getValue();
                Map<Integer, Double> otherRatings = userRatings.get(otherUser);
                if (otherRatings != null && otherRatings.containsKey(item)) {
                    numerator += sim * otherRatings.get(item);
                    denominator += Math.abs(sim);
                }
            }

            if (denominator > 0) {
                double predicted = numerator / denominator;
                predictions.add(new double[] { item, predicted });
                System.out.printf("  Item %d (%s) : %.2f%n",
                        (int) item, ITEM_NAMES.getOrDefault((int) item, "Unknown"), predicted);
            }
        }

        // 5. Sort predictions by rating (descending) and pick top-N
        predictions.sort((a, b) -> Double.compare(b[1], a[1]));

        System.out.println("\n==============================================");
        System.out.printf("   TOP %d RECOMMENDATIONS FOR USER %d%n", topN, targetUser);
        System.out.println("==============================================");
        int count = 0;
        for (double[] p : predictions) {
            if (count >= topN)
                break;
            int itemId = (int) p[0];
            System.out.printf("  #%d  Item %d (%s) — Predicted Rating: %.2f%n",
                    count + 1, itemId, ITEM_NAMES.getOrDefault(itemId, "Unknown"), p[1]);
            count++;
        }

        if (count == 0) {
            System.out.println("  No recommendations could be generated.");
        }

        System.out.println("\n--- Done ---");
    }

    /**
     * Loads raw rating data into the userRatings map and item set.
     */
    private static void loadData() {
        for (double[] row : RATINGS_DATA) {
            int userId = (int) row[0];
            int itemId = (int) row[1];
            double rating = row[2];
            userRatings.computeIfAbsent(userId, k -> new LinkedHashMap<>()).put(itemId, rating);
            allItems.add(itemId);
        }
    }

    /**
     * Computes the Pearson Correlation Coefficient between two users
     * based on their co-rated items.
     *
     * Formula:
     * r = Σ((x_i - x̄)(y_i - ȳ)) / sqrt(Σ(x_i - x̄)² * Σ(y_i - ȳ)²)
     *
     * Returns a value between -1 (opposite tastes) and +1 (identical tastes).
     */
    private static double pearsonCorrelation(int user1, int user2) {
        Map<Integer, Double> ratings1 = userRatings.getOrDefault(user1, Collections.emptyMap());
        Map<Integer, Double> ratings2 = userRatings.getOrDefault(user2, Collections.emptyMap());

        // Find co-rated items
        List<Integer> commonItems = new ArrayList<>();
        for (int item : ratings1.keySet()) {
            if (ratings2.containsKey(item)) {
                commonItems.add(item);
            }
        }

        int n = commonItems.size();
        if (n == 0)
            return 0.0; // No common ratings — no correlation

        // Compute means
        double mean1 = 0, mean2 = 0;
        for (int item : commonItems) {
            mean1 += ratings1.get(item);
            mean2 += ratings2.get(item);
        }
        mean1 /= n;
        mean2 /= n;

        // Compute Pearson components
        double numerator = 0, denom1 = 0, denom2 = 0;
        for (int item : commonItems) {
            double diff1 = ratings1.get(item) - mean1;
            double diff2 = ratings2.get(item) - mean2;
            numerator += diff1 * diff2;
            denom1 += diff1 * diff1;
            denom2 += diff2 * diff2;
        }

        double denominator = Math.sqrt(denom1 * denom2);
        if (denominator == 0)
            return 0.0; // Avoid division by zero

        return numerator / denominator;
    }
}
