package subscription_service.dto;

public class CredentialResponse {

    private String message;
    private String username;
    private String password;
    private String planName;
    private String expiryDate;

    public CredentialResponse(String message, String username,
                               String password, String planName, String expiryDate) {
        this.message    = message;
        this.username   = username;
        this.password   = password;
        this.planName   = planName;
        this.expiryDate = expiryDate;
    }

    public String getMessage()    { return message; }
    public String getUsername()   { return username; }
    public String getPassword()   { return password; }
    public String getPlanName()   { return planName; }
    public String getExpiryDate() { return expiryDate; }
}