package projectmanagement;

public record RegistrationResult(int accessCode, String reason) {

    public boolean success() {
        return accessCode > 0;
    }
}