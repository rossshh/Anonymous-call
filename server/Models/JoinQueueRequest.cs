namespace AnonymousServer.Models;

public class JoinQueueRequest
{
    public string SessionId { get; set; } = string.Empty;
    public string DisplayName { get; set; } = string.Empty;
    public string Gender { get; set; } = "any";           // "male", "female", "any"
    public string PreferredGender { get; set; } = "any";  // "male", "female", "any"
    public string CountryCode { get; set; } = string.Empty;
}
