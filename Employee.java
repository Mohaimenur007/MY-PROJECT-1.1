/** One employee record. Every field is kept as text, so phone numbers keep their leading 0 and long NID numbers fit. */
public class Employee {
    public static final String[] COLUMNS = { "Name", "Father's Name", "Date of Birth", "Salary", "Address", "Phone", "Email", "Education", "Designation", "NID Number", "Employee ID" };

    public String name = "", fatherName = "", dob = "", salary = "", address = "", phone = "", email = "", education = "", designation = "", nid = "", id = "";

    public String[] toArray() { return new String[] { name, fatherName, dob, salary, address, phone, email, education, designation, nid, id }; }

    public static Employee fromArray(String[] v) {
        Employee e = new Employee();
        String[] f = new String[11];
        for (int i = 0; i < 11; i++) f[i] = i < v.length ? v[i].trim() : "";
        e.name = f[0]; e.fatherName = f[1]; e.dob = f[2]; e.salary = f[3]; e.address = f[4]; e.phone = f[5];
        e.email = f[6]; e.education = f[7]; e.designation = f[8]; e.nid = f[9]; e.id = f[10];
        return e;
    }

    /** One line of the tab-separated file (same column order as the original app). */
    public String toLine() {
        StringBuilder sb = new StringBuilder();
        String[] v = toArray();
        for (int i = 0; i < v.length; i++) { if (i > 0) sb.append('\t'); sb.append(clean(v[i])); }
        return sb.toString();
    }
    private static String clean(String s) { return s == null ? "" : s.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ').trim(); }

    public double salaryValue() {
        try { return Double.parseDouble(salary.replace(",", "")); } catch (NumberFormatException ex) { return 0; }
    }

    public Employee copy() { return fromArray(toArray()); }
}
