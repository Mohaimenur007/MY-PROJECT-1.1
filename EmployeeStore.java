import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Reads and writes employee_details.txt.
 * The whole file is rewritten on every change, so an update replaces the old record instead of adding a second copy.
 */
public class EmployeeStore {
    private final File file;
    private final List<Employee> list = new ArrayList<Employee>();
    private final Random random = new Random();

    public EmployeeStore(File file) { this.file = file; load(); }

    public List<Employee> all() { return Collections.unmodifiableList(list); }

    public void load() {
        list.clear();
        if (!file.exists()) return;
        Map<String, Employee> byId = new LinkedHashMap<String, Employee>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Employee e = Employee.fromArray(line.split("\t", -1));
                if (e.id.isEmpty()) continue;
                byId.put(e.id, e); // older files may hold a stale copy from the old update bug: the latest line wins
            }
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not read " + file.getName(), ex);
        }
        list.addAll(byId.values());
    }

    private void save() {
        File tmp = new File(file.getAbsoluteFile().getParentFile(), file.getName() + ".tmp");
        try (Writer w = new OutputStreamWriter(new FileOutputStream(tmp), StandardCharsets.UTF_8)) {
            for (Employee e : list) { w.write(e.toLine()); w.write(System.lineSeparator()); }
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not save " + file.getName(), ex);
        }
        if (file.exists() && !file.delete()) throw new UncheckedIOException(new IOException("Could not replace " + file.getName()));
        if (!tmp.renameTo(file)) throw new UncheckedIOException(new IOException("Could not write " + file.getName()));
    }

    public Employee find(String id) {
        for (Employee e : list) if (e.id.equals(id)) return e;
        return null;
    }

    /** A five-digit ID that no other employee has. */
    public String newId() {
        String id;
        do { id = String.valueOf(10000 + random.nextInt(90000)); } while (find(id) != null);
        return id;
    }

    public void add(Employee e) {
        if (e.id.isEmpty()) e.id = newId();
        if (find(e.id) != null) throw new IllegalArgumentException("An employee with ID " + e.id + " already exists.");
        list.add(e); save();
    }

    public void update(Employee e) {
        for (int i = 0; i < list.size(); i++) if (list.get(i).id.equals(e.id)) { list.set(i, e); save(); return; }
        throw new IllegalArgumentException("No employee with ID " + e.id + ".");
    }

    public boolean remove(String id) {
        Employee e = find(id);
        if (e == null) return false;
        list.remove(e); save(); return true;
    }

    /** Checks a record and returns a message per field that is wrong (empty map when everything is fine). */
    public static Map<String, String> validate(Employee e) {
        Map<String, String> err = new LinkedHashMap<String, String>();
        if (e.name.length() < 2) err.put("name", "Enter the full name.");
        if (e.fatherName.length() < 2) err.put("fatherName", "Enter the father's name.");
        if (!e.dob.matches("\\d{2}/\\d{2}/\\d{4}")) err.put("dob", "Use the format DD/MM/YYYY.");
        else {
            try {
                java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("dd/MM/yyyy"); f.setLenient(false);
                Date d = f.parse(e.dob);
                Calendar c = Calendar.getInstance(); c.add(Calendar.YEAR, -16);
                if (d.after(c.getTime())) err.put("dob", "The employee must be at least 16.");
            } catch (java.text.ParseException ex) { err.put("dob", "That date does not exist."); }
        }
        if (!e.salary.matches("\\d{1,9}(\\.\\d{1,2})?") || e.salaryValue() <= 0) err.put("salary", "Enter a positive number, e.g. 45000.");
        if (e.address.length() < 3) err.put("address", "Enter the address.");
        if (!e.phone.matches("01\\d{9}")) err.put("phone", "Use an 11-digit number starting with 01.");
        if (!e.email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) err.put("email", "Enter a valid email address.");
        if (e.designation.length() < 2) err.put("designation", "Enter the job title.");
        if (!e.nid.matches("\\d{10}|\\d{13}|\\d{17}")) err.put("nid", "NID numbers have 10, 13 or 17 digits.");
        return err;
    }
}
