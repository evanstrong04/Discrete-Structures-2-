package regex;
import java.io.*;
import java.util.*;
import java.util.regex.*;

public class delanojxstrongerRegEx {

public boolean isLengthValid(String inEmailAddress) {
    int pos = inEmailAddress.indexOf('@');
    if (pos < 0) return false;

    String localuserName = inEmailAddress.substring(0, pos);
    String domainPart = inEmailAddress.substring(pos + 1);

    if (localuserName.length() > 64) return false;
    if (domainPart.length() > 255) return false;
    if (localuserName.length() + domainPart.length() > 254) return false;

    return true;
}

public void search(String inPatternString, String inText) {
    Pattern r = Pattern.compile(inPatternString, Pattern.CASE_INSENSITIVE);
    Matcher m = r.matcher(inText);

    List<String> allEmails = new ArrayList<>();
    Map<String, Integer> frequencyMap = new HashMap<>();

    while (m.find()) {
        String email = m.group(0);
        if (isLengthValid(email)) {
            allEmails.add(email);
            frequencyMap.put(email, frequencyMap.getOrDefault(email, 0) + 1);
        }
    }

    try (PrintWriter outAll = new PrintWriter(new FileWriter("delanojxstronger_all_emailaddresses.txt"))) {
        Set<String> uniqueEmails = new HashSet<>(allEmails);
        for (String email : uniqueEmails) {
            outAll.println(email);
        }
        System.out.println("Unique emails found: " + uniqueEmails.size());
    } catch (IOException e) {
        e.printStackTrace();
    }

    try (PrintWriter outSorted = new PrintWriter(new FileWriter("delanojxstronger_sorted_emailaddresses.txt"))) {
        List<Map.Entry<String, Integer>> sortedList = new ArrayList<>(frequencyMap.entrySet());
        sortedList.sort((a, b) -> b.getValue().compareTo(a.getValue())); 

        for (Map.Entry<String, Integer> entry : sortedList) {
            outSorted.println(entry.getKey() + " " + entry.getValue());
        }

        System.out.println("Total emails found: " + allEmails.size());
        System.out.println("Top 10 most frequent emails:");
        for (int i = 0; i < Math.min(10, sortedList.size()); i++) {
            Map.Entry<String, Integer> entry = sortedList.get(i);
            System.out.println("#" + (i+1) + " " + entry.getKey() + " " + entry.getValue());
        }

    } catch (IOException e) {
        e.printStackTrace();
    }
}

public String loadFile(String inFilename) throws IOException {
    StringBuilder sb = new StringBuilder();
    try (BufferedReader br = new BufferedReader(new FileReader(inFilename))) {
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line.toLowerCase()).append(System.lineSeparator());
        }
    }
    return sb.toString();
}

public static void main(String[] args) {


    try {
        delanojxstrongerRegEx djre = new delanojxstrongerRegEx();

        String patternLocal = "(\"([^\"]+)\"|[A-Za-z0-9!#$%&*+/=?^_`{|}~-]+(?:\\.[A-Za-z0-9!#$%&*+/=?^_`{|}~-]+)*)";
        String patternDomain = "([A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)*|\\[[0-9:.]+\\])";
        String emailPattern = patternLocal + "@" + patternDomain;

        String text = djre.loadFile(args[0]);
        System.out.println("Regex: " + emailPattern);
        System.out.println("This regex finds emails by matching two main parts:");
        System.out.println("1) Local part:");
        System.out.println("   - \"([^\"]+)\" matches quoted strings like \"name\", allowing almost any character inside quotes.");
        System.out.println("   - [A-Za-z0-9!#$%&*+/=?^_`{|}~-]+(?:\\.[A-Za-z0-9!#$%&*+/=?^_`{|}~-]+)* matches unquoted sequences");
        System.out.println("     of letters, digits, and allowed special characters, optionally separated by dots.");
        System.out.println("     This prevents invalid characters like spaces or single quotes from being included.");
        System.out.println("2) Domain part:");
        System.out.println("   - [A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)* matches domain names with letters, digits, hyphens, and dots.");
        System.out.println("   - \\[[0-9:.]+\\] matches IP addresses enclosed in square bracketss.");
        System.out.println("Together, these two parts allow the regex to capture standard emails and quoted local-parts, while rejecting invalid formats.");

        djre.search(emailPattern, text);

    } catch (Exception e) {
        e.printStackTrace();
    }
}

}
