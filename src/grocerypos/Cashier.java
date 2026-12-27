package grocerypos;

public class Cashier extends StaffUser {

    private String counterNo;

    public Cashier() {
        super();
        this.counterNo = "Counter 1";
    }

    public Cashier(String staffId, String staffName, String counterNo) {
        super(staffId, staffName);
        this.counterNo = counterNo;
    }

    public String getCounterNo() {
        return counterNo;
    }

    public void setCounterNo(String counterNo) {
        this.counterNo = counterNo;
    }

    @Override
    public String getRole() {
        return "Cashier";
    }

    @Override
    public void printStaffInfo() {
        System.out.println("Cashier: " + getStaffName() + " [" + getStaffId() + "] | " + counterNo);
    }
}