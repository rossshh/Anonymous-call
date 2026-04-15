using System.Collections.Concurrent;
using AnonymousServer.Models;
using Microsoft.AspNetCore.Mvc;

namespace AnonymousServer.Controllers;

[ApiController]
[Route("api/report")]
public class ReportController : ControllerBase
{
    // In-memory store — in production, use a database
    private static readonly ConcurrentBag<ReportRequest> _reports = new();
    private readonly ILogger<ReportController> _logger;

    public ReportController(ILogger<ReportController> logger)
    {
        _logger = logger;
    }

    /// <summary>
    /// Submit a user report.
    /// </summary>
    [HttpPost]
    public IActionResult ReportUser([FromBody] ReportRequest report)
    {
        if (report == null || string.IsNullOrWhiteSpace(report.ReporterSessionId))
        {
            return BadRequest(new { error = "Invalid report" });
        }

        _reports.Add(report);

        _logger.LogWarning("Report submitted: {Reporter} reported {Reported} in room {Room} for: {Reason}",
            report.ReporterSessionId,
            report.ReportedSessionId,
            report.RoomName,
            report.Reason);

        return Ok(new { message = "Report submitted successfully" });
    }

    /// <summary>
    /// Get all reports (admin endpoint — in production, protect with auth).
    /// </summary>
    [HttpGet]
    public IActionResult GetReports()
    {
        return Ok(_reports.ToArray());
    }
}
