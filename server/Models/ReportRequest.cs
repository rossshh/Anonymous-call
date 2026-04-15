namespace AnonymousServer.Models;

public class ReportRequest
{
    public string ReporterSessionId { get; set; } = string.Empty;
    public string ReportedSessionId { get; set; } = string.Empty;
    public string RoomName { get; set; } = string.Empty;
    public string Reason { get; set; } = string.Empty;
}
