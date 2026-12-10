// Developer-only key provisioning tool (JDK21 source launch). Does not alter production code.
// Run ONLY from backend/setup-local.ps1. Private keys must NEVER be committed or shared.
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import java.util.List;
public class GenerateDevRsaKeys {
  private static String pem(String type, byte[] data) {
    return "-----BEGIN " + type + "-----\n"
        + Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(data)
        + "\n-----END " + type + "-----\n";
  }
  public static void main(String[] args) throws Exception {
    if (args.length != 1) throw new IllegalArgumentException("Required local output directory");
    Path dir = Path.of(args[0]).toAbsolutePath().normalize();
    if (Files.exists(dir) && Files.isSymbolicLink(dir)) throw new IllegalStateException("Output directory cannot be symlink");
    Files.createDirectories(dir);
    List<String> fileNames = List.of("access-private.pem", "access-public.pem", "refresh-private.pem", "refresh-public.pem");
    for (String file : fileNames) {
      if (Files.exists(dir.resolve(file), LinkOption.NOFOLLOW_LINKS))
        throw new IllegalStateException("DEV key file already exists. Refusing to overwrite any key. Resolve .local/ manually.");
    }
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(3072);
    KeyPair access = generator.generateKeyPair();
    KeyPair refresh = generator.generateKeyPair();
    Files.writeString(dir.resolve("access-private.pem"), pem("PRIVATE KEY", access.getPrivate().getEncoded()), StandardCharsets.US_ASCII, StandardOpenOption.CREATE_NEW);
    Files.writeString(dir.resolve("access-public.pem"), pem("PUBLIC KEY", access.getPublic().getEncoded()), StandardCharsets.US_ASCII, StandardOpenOption.CREATE_NEW);
    Files.writeString(dir.resolve("refresh-private.pem"), pem("PRIVATE KEY", refresh.getPrivate().getEncoded()), StandardCharsets.US_ASCII, StandardOpenOption.CREATE_NEW);
    Files.writeString(dir.resolve("refresh-public.pem"), pem("PUBLIC KEY", refresh.getPublic().getEncoded()), StandardCharsets.US_ASCII, StandardOpenOption.CREATE_NEW);
    System.out.println("Generated two RSA-3072 DEV key pairs in .local/; do not share or commit PRIVATE keys.");
  }
}
