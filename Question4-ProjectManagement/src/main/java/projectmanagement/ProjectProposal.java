package projectmanagement;

public record ProjectProposal(
    String name,
    String description,
    int hours,
    String firstName,
    String lastName,
    String email,
    String phone,
    String organization
) {}