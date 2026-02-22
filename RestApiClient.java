import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;

/**
 * RestApiClient
 * Demonstrates consuming a public REST API and extracting structured data.
 */
public class RestApiClient {
    public static void main(String[] args) {
        try {
            // Public REST API endpoint fetching mock post data
            String urlString = "https://jsonplaceholder.typicode.com/posts/1";
            URL url = URI.create(urlString).toURL();

            System.out.println("Connecting to API...");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            if (conn.getResponseCode() != 200) {
                throw new RuntimeException("Failed : HTTP error code : " + conn.getResponseCode());
            }

            BufferedReader br = new BufferedReader(new InputStreamReader((conn.getInputStream())));
            StringBuilder response = new StringBuilder();
            String output;
            while ((output = br.readLine()) != null) {
                response.append(output).append("\n");
            }
            conn.disconnect();

            System.out.println("\n--- Raw JSON Response ---");
            System.out.println(response.toString());

            // Extract values and display them in a structured format
            System.out.println("\n--- Structured Output ---");
            String json = response.toString();

            String userId = extractValue(json, "userId");
            String id = extractValue(json, "id");
            String title = extractValue(json, "title");
            String body = extractValue(json, "body");

            System.out.println("Post ID   : " + id);
            System.out.println("User ID   : " + userId);
            System.out.println("Title     : " + title);
            System.out.println("Body      : " + body.replace("\\n", " "));

        } catch (Exception e) {
            System.err.println("Error fetching data from the API.");
            e.printStackTrace();
        }
    }

    /**
     * A very basic JSON string extractor targeting flat key-value pairs.
     * For production code, libraries like Jackson or Gson are highly recommended.
     */
    private static String extractValue(String json, String key) {
        String searchKey = "\"" + key + "\":";
        int startIndex = json.indexOf(searchKey);
        if (startIndex == -1)
            return null;

        startIndex += searchKey.length();

        while (json.charAt(startIndex) == ' ' || json.charAt(startIndex) == '"') {
            startIndex++;
        }

        int endIndex = json.indexOf("\"", startIndex);
        if (endIndex == -1)
            endIndex = json.indexOf(",", startIndex);
        if (endIndex == -1)
            endIndex = json.indexOf("\n", startIndex);

        return json.substring(startIndex, endIndex).trim();
    }
}
