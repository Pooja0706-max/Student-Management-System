package model;

import java.util.List;
import java.util.ArrayList;

public class Teacher {
    private int id;
    private String username;
    private String password;
    private String name;
    private String email;
    private String phone;
    private String subject;
    private String qualification;
    private String profilePhoto;
    private String assignedClass; // primary class (backward compat)
    private List<String> assignedClasses = new ArrayList<>(); // multi-class support

    public Teacher() {}

    public Teacher(int id, String username, String password, String name, String assignedClass) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.name = name;
        this.assignedClass = assignedClass;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }

    public String getProfilePhoto() { return profilePhoto; }
    public void setProfilePhoto(String profilePhoto) { this.profilePhoto = profilePhoto; }

    public String getAssignedClass() { return assignedClass; }
    public void setAssignedClass(String assignedClass) { this.assignedClass = assignedClass; }

    public List<String> getAssignedClasses() { return assignedClasses; }
    public void setAssignedClasses(List<String> assignedClasses) { this.assignedClasses = assignedClasses; }

    /** Convenience: returns assignedClasses if populated, else wraps assignedClass */
    public List<String> getEffectiveClasses() {
        if (assignedClasses != null && !assignedClasses.isEmpty()) return assignedClasses;
        if (assignedClass != null && !assignedClass.isEmpty()) {
            List<String> single = new ArrayList<>();
            single.add(assignedClass);
            return single;
        }
        return new ArrayList<>();
    }
}
