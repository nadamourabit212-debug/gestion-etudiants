import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.*;
public class InspectDocx {
  public static void main(String[] args) throws Exception {
    String[] files = {
      "src/main/resources/templates/Attestation d'inscription.docx",
      "src/main/resources/templates/Attestation de Scolarite.docx",
      "src/main/resources/templates/ATTESTATIONDEREUSSITEtemplate.docx"
    };
    for (String path : files) {
      System.out.println("==== " + path + " ====");
      try (ZipFile zip = new ZipFile(path)) {
        ZipEntry entry = zip.getEntry("word/document.xml");
        if (entry == null) continue;
        try (BufferedReader in = new BufferedReader(new InputStreamReader(zip.getInputStream(entry), StandardCharsets.UTF_8))) {
          StringBuilder sb = new StringBuilder();
          String line;
          while ((line = in.readLine()) != null) sb.append(line).append('\n');
          String text = sb.toString().replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ");
          System.out.println(text.substring(0, Math.min(6000, text.length())));
        }
      }
    }
  }
}
