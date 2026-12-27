package grocerypos;

public abstract class StaffUser {

    protected String staffId;
    protected String staffName;

    public StaffUser() {
        this.staffId = "S001";
        this.staffName = "Staff";
    }

    public StaffUser(String staffId, String staffName) {
        this.staffId = staffId;
        this.staffName = staffName;
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    public abstract String getRole();

    public void printStaffInfo() {
        System.out.println("Staff: " + staffName + " (" + staffId + ") - " + getRole());
    }
}