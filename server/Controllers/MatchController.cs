using AnonymousServer.Models;
using AnonymousServer.Services;
using Microsoft.AspNetCore.Mvc;

namespace AnonymousServer.Controllers;

[ApiController]
[Route("api/match")]
public class MatchController : ControllerBase
{
    private readonly MatchmakingService _matchmakingService;
    private readonly ILogger<MatchController> _logger;

    public MatchController(MatchmakingService matchmakingService, ILogger<MatchController> logger)
    {
        _matchmakingService = matchmakingService;
        _logger = logger;
    }

    /// <summary>
    /// Join the matchmaking queue. Long-polls until a match is found or timeout.
    /// </summary>
    [HttpPost("join")]
    public async Task<IActionResult> JoinQueue(
        [FromQuery] string sessionId,
        [FromQuery] string displayName,
        [FromQuery] string gender = "any",
        [FromQuery] string preferredGender = "any",
        [FromQuery] string countryCode = "")
    {
        if (string.IsNullOrWhiteSpace(sessionId) || string.IsNullOrWhiteSpace(displayName))
        {
            return BadRequest(new { error = "sessionId and displayName are required" });
        }

        var request = new JoinQueueRequest
        {
            SessionId = sessionId,
            DisplayName = displayName,
            Gender = gender,
            PreferredGender = preferredGender,
            CountryCode = countryCode
        };

        _logger.LogInformation("Join queue: {SessionId} ({DisplayName}), gender={Gender}, preferred={Preferred}",
            sessionId, displayName, gender, preferredGender);

        var result = await _matchmakingService.JoinQueueAsync(request, HttpContext.RequestAborted);

        if (result == null)
        {
            // No match found within timeout — client should retry
            return StatusCode(204); // No Content
        }

        return Ok(result);
    }

    /// <summary>
    /// Leave the matchmaking queue.
    /// </summary>
    [HttpPost("leave")]
    public IActionResult LeaveQueue([FromQuery] string sessionId)
    {
        if (string.IsNullOrWhiteSpace(sessionId))
        {
            return BadRequest(new { error = "sessionId is required" });
        }

        _matchmakingService.LeaveQueue(sessionId);
        return Ok();
    }

    /// <summary>
    /// Skip current match and re-enter queue for a new partner.
    /// </summary>
    [HttpPost("next")]
    public async Task<IActionResult> SkipAndRequeue(
        [FromQuery] string sessionId,
        [FromQuery] string currentRoom)
    {
        if (string.IsNullOrWhiteSpace(sessionId))
        {
            return BadRequest(new { error = "sessionId is required" });
        }

        var result = await _matchmakingService.SkipAndRequeueAsync(sessionId, currentRoom, HttpContext.RequestAborted);

        if (result == null)
        {
            return StatusCode(204);
        }

        return Ok(result);
    }

    /// <summary>
    /// Get current online/queue status.
    /// </summary>
    [HttpGet("status")]
    public IActionResult GetStatus()
    {
        var status = _matchmakingService.GetStatus();
        return Ok(status);
    }
}
