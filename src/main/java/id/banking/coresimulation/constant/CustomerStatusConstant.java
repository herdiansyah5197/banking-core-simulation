package id.banking.coresimulation.constant;

public enum CustomerStatusConstant {


    ACTIVE(1, "Active"),
    BLOCKED(2, "Blocked"),
    CLOSE(3, "Closed"),
    DORMANT(4, "Dormant");


    private final int status;
    private final String description;

    CustomerStatusConstant(int status, String description) {
        this.status = status;
        this.description = description;
    }

    public int getStatus() {
        return this.status;
    }

    public String getDescription() {
        return description;
    }

    public static CustomerStatusConstant getByStatusCode(int status) {
        if (CustomerStatusConstant.ACTIVE.getStatus() == status) {
            return CustomerStatusConstant.ACTIVE;
        } else if (CustomerStatusConstant.BLOCKED.getStatus() == status) {
            return CustomerStatusConstant.BLOCKED;
        } else if (CustomerStatusConstant.CLOSE.getStatus() == status) {
            return CustomerStatusConstant.CLOSE;
        } else if (CustomerStatusConstant.DORMANT.getStatus() == status) {
            return CustomerStatusConstant.DORMANT;
        }
            return null;
    }
}
