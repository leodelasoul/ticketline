package at.ac.tuwien.sepr.groupphase.backend.enums;

public enum UserStatusSearchParameter {
    ALL(null),
    YES(true),
    NO(false);

    private final Boolean value;

    UserStatusSearchParameter(Boolean value) {
        this.value = value;
    }

    public Boolean getValue() {
        return value;
    }
}