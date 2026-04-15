namespace AnonymousServer.Models;

public class QueueEntry
{
    public string SessionId { get; set; } = string.Empty;
    public string DisplayName { get; set; } = string.Empty;
    public string Gender { get; set; } = "any";
    public string PreferredGender { get; set; } = "any";
    public string CountryCode { get; set; } = string.Empty;
    public DateTime JoinedAt { get; set; } = DateTime.UtcNow;

    /// <summary>
    /// TaskCompletionSource used for long-polling — set when a match is found.
    /// </summary>
    public TaskCompletionSource<MatchResultResponse?> MatchTcs { get; set; } = new();
}
