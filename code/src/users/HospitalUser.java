package users;

/** Authenticated user data passed from login to the role-based UI. */
public record HospitalUser(String username, String role) { }
