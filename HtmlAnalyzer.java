import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Stack;

public class HtmlAnalyzer {
    
    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage: java HtmlAnalyzer <url>");
            return;
        }
        
        try {
            String htmlContent = fetchHtmlContent(args[0]);
            if (htmlContent != null) {
                String result = analyzeHtml(htmlContent);
                System.out.println(result);
            }
        } catch (Exception e) {
            System.out.println("URL connection error");
        }
    }
    
    private static String fetchHtmlContent(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        
        int responseCode = connection.getResponseCode();
        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw new Exception("HTTP error code: " + responseCode);
        }
        
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        
        connection.disconnect();
        return content.toString();
    }
    
    private static String analyzeHtml(String htmlContent) {
        String[] lines = htmlContent.split("\n");
        Stack<String> tagStack = new Stack<>();
        String deepestText = null;
        int maxDepth = -1;
        int currentDepth = 0;
        int lineNumber = 0;
        
        for (String line : lines) {
            lineNumber++;
            String trimmedLine = line.trim();
            
            // Skip empty lines
            if (trimmedLine.isEmpty()) {
                continue;
            }
            
            if (isOpeningTag(trimmedLine)) {
                tagStack.push(trimmedLine);
                currentDepth = tagStack.size();
            } else if (isClosingTag(trimmedLine)) {
                if (tagStack.isEmpty()) {
                    return "malformed HTML";
                }
                
                String openingTag = tagStack.peek();
                String expectedClosingTag = "</" + openingTag.substring(1);
                
                if (!trimmedLine.equals(expectedClosingTag)) {
                    return "malformed HTML";
                }
                
                tagStack.pop();
                currentDepth = tagStack.size();
            } else if (isTextContent(trimmedLine)) {
                // Text content found
                if (currentDepth > maxDepth) {
                    maxDepth = currentDepth;
                    deepestText = trimmedLine;
                }
            } else {
                // Invalid line format
                return "malformed HTML";
            }
        }
        
        // Check if all tags were properly closed
        if (!tagStack.isEmpty()) {
            return "malformed HTML";
        }
        
        return deepestText != null ? deepestText : "";
    }
    
    private static boolean isOpeningTag(String line) {
        return line.matches("^<[a-zA-Z][a-zA-Z0-9]*>$");
    }
    
    private static boolean isClosingTag(String line) {
        return line.matches("^</[a-zA-Z][a-zA-Z0-9]*>$");
    }
    
    private static boolean isTextContent(String line) {
        return !line.startsWith("<") || !line.endsWith(">");
    }
}