import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Properties;

/**
 * Sign-in details live in users.properties as a salted SHA-256 hash, not in the source code.
 * The first run creates the default account java / 1234; change it from Settings.
 */
public class Auth {
    private final File file;
    private final Properties props = new Properties();

    public Auth(File file) {
        this.file = file;
        if (file.exists()) {
            try (Reader r = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) { props.load(r); }
            catch (IOException ex) { throw new UncheckedIOException(ex); }
        }
        if (props.getProperty("username") == null) set("java", "1234");
    }

    public String username() { return props.getProperty("username"); }

    public boolean check(String user, char[] password) {
        if (!user.equals(props.getProperty("username"))) return false;
        String expected = props.getProperty("hash", "");
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), hash(props.getProperty("salt", ""), password).getBytes(StandardCharsets.UTF_8));
    }

    public void set(String user, String password) { set(user, password.toCharArray()); }

    public void set(String user, char[] password) {
        byte[] s = new byte[16]; new SecureRandom().nextBytes(s);
        String salt = hex(s);
        props.setProperty("username", user);
        props.setProperty("salt", salt);
        props.setProperty("hash", hash(salt, password));
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            props.store(w, "Employee Management sign-in (salted SHA-256). Delete this file to reset to java / 1234.");
        } catch (IOException ex) { throw new UncheckedIOException(ex); }
    }

    private static String hash(String salt, char[] password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt.getBytes(StandardCharsets.UTF_8));
            md.update(new String(password).getBytes(StandardCharsets.UTF_8));
            byte[] h = md.digest();
            for (int i = 0; i < 9999; i++) h = md.digest(h); // slow it down a little
            return hex(h);
        } catch (NoSuchAlgorithmException ex) { throw new IllegalStateException(ex); }
    }

    private static String hex(byte[] b) { StringBuilder sb = new StringBuilder(); for (byte x : b) sb.append(String.format("%02x", x)); return sb.toString(); }
}
