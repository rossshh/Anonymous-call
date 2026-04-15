using System.Collections.Concurrent;
using AnonymousServer.Models;

namespace AnonymousServer.Services;

public class MatchmakingService : IDisposable
{
    private readonly ConcurrentDictionary<string, QueueEntry> _queue = new();
    private readonly LiveKitTokenService _tokenService;
    private readonly ILogger<MatchmakingService> _logger;
    private readonly Timer _cleanupTimer;

    // Track total connections for online count
    private int _totalConnections = 0;

    public MatchmakingService(LiveKitTokenService tokenService, ILogger<MatchmakingService> logger)
    {
        _tokenService = tokenService;
        _logger = logger;

        // Cleanup stale entries every 30 seconds
        _cleanupTimer = new Timer(CleanupStaleEntries, null, TimeSpan.FromSeconds(30), TimeSpan.FromSeconds(30));
    }

    /// <summary>
    /// Adds a user to the matchmaking queue and waits for a match (long-polling).
    /// Returns a match result when found, or null if timeout/cancelled.
    /// </summary>
    public async Task<MatchResultResponse?> JoinQueueAsync(JoinQueueRequest request, CancellationToken cancellationToken)
    {
        Interlocked.Increment(ref _totalConnections);

        // Remove any existing entry for this session
        _queue.TryRemove(request.SessionId, out var oldEntry);
        oldEntry?.MatchTcs.TrySetCanceled();

        var entry = new QueueEntry
        {
            SessionId = request.SessionId,
            DisplayName = request.DisplayName,
            Gender = request.Gender,
            PreferredGender = request.PreferredGender,
            CountryCode = request.CountryCode,
            JoinedAt = DateTime.UtcNow
        };

        // Try to find an immediate match
        var match = TryFindMatch(entry);
        if (match != null)
        {
            return match;
        }

        // No immediate match — add to queue and wait (long-poll)
        _queue[request.SessionId] = entry;
        _logger.LogInformation("User {SessionId} ({DisplayName}) joined queue. Queue size: {Count}",
            request.SessionId, request.DisplayName, _queue.Count);

        try
        {
            // Wait up to 25 seconds for a match
            using var timeoutCts = new CancellationTokenSource(TimeSpan.FromSeconds(25));
            using var linkedCts = CancellationTokenSource.CreateLinkedTokenSource(cancellationToken, timeoutCts.Token);

            var result = await entry.MatchTcs.Task.WaitAsync(linkedCts.Token);
            return result;
        }
        catch (OperationCanceledException)
        {
            // Timeout or client cancelled — remove from queue
            _queue.TryRemove(request.SessionId, out _);
            Interlocked.Decrement(ref _totalConnections);
            return null;
        }
    }

    /// <summary>
    /// Removes a user from the matchmaking queue.
    /// </summary>
    public void LeaveQueue(string sessionId)
    {
        if (_queue.TryRemove(sessionId, out var entry))
        {
            entry.MatchTcs.TrySetCanceled();
            _logger.LogInformation("User {SessionId} left queue. Queue size: {Count}", sessionId, _queue.Count);
        }
        Interlocked.Decrement(ref _totalConnections);
    }

    /// <summary>
    /// Skips current match and re-enters queue for a new match.
    /// </summary>
    public async Task<MatchResultResponse?> SkipAndRequeueAsync(string sessionId, string currentRoom, CancellationToken cancellationToken)
    {
        // Remove from current queue position
        _queue.TryRemove(sessionId, out var oldEntry);
        oldEntry?.MatchTcs.TrySetCanceled();

        // Re-enter queue with same parameters
        var request = new JoinQueueRequest
        {
            SessionId = sessionId,
            DisplayName = oldEntry?.DisplayName ?? "User",
            Gender = oldEntry?.Gender ?? "any",
            PreferredGender = oldEntry?.PreferredGender ?? "any",
            CountryCode = oldEntry?.CountryCode ?? ""
        };

        return await JoinQueueAsync(request, cancellationToken);
    }

    /// <summary>
    /// Returns the current online and queue counts.
    /// </summary>
    public OnlineStatusResponse GetStatus()
    {
        return new OnlineStatusResponse
        {
            OnlineCount = Math.Max(_totalConnections, _queue.Count),
            QueueCount = _queue.Count
        };
    }

    /// <summary>
    /// Attempts to find a compatible match in the queue for the given entry.
    /// </summary>
    private MatchResultResponse? TryFindMatch(QueueEntry newEntry)
    {
        foreach (var kvp in _queue)
        {
            var candidate = kvp.Value;

            // Don't match with self
            if (candidate.SessionId == newEntry.SessionId) continue;

            // Check gender compatibility
            if (!IsGenderCompatible(newEntry, candidate)) continue;

            // Check country preference (soft filter — prefer same country but allow any)
            // For now, we match anyone, but prioritize same country
            // This is a simple implementation; a production system would score matches

            // Match found! Remove candidate from queue
            if (_queue.TryRemove(candidate.SessionId, out _))
            {
                var roomName = _tokenService.GenerateRoomName();
                var livekitUrl = _tokenService.GetLiveKitUrl();

                // Generate tokens for both participants
                var token1 = _tokenService.GenerateToken(roomName, newEntry.SessionId, newEntry.DisplayName);
                var token2 = _tokenService.GenerateToken(roomName, candidate.SessionId, candidate.DisplayName);

                // Notify the waiting candidate
                var candidateResult = new MatchResultResponse
                {
                    RoomName = roomName,
                    Token = token2,
                    LivekitUrl = livekitUrl
                };
                candidate.MatchTcs.TrySetResult(candidateResult);

                // Return result for the new entrant
                var newEntrantResult = new MatchResultResponse
                {
                    RoomName = roomName,
                    Token = token1,
                    LivekitUrl = livekitUrl
                };

                _logger.LogInformation("Match found: {User1} <-> {User2} in room {Room}",
                    newEntry.SessionId, candidate.SessionId, roomName);

                return newEntrantResult;
            }
        }

        return null;
    }

    /// <summary>
    /// Checks if two queue entries are gender-compatible for matching.
    /// </summary>
    private static bool IsGenderCompatible(QueueEntry a, QueueEntry b)
    {
        // If either prefers "any", they're compatible with anyone
        bool aAcceptsB = a.PreferredGender == "any" || a.PreferredGender == b.Gender || b.Gender == "any";
        bool bAcceptsA = b.PreferredGender == "any" || b.PreferredGender == a.Gender || a.Gender == "any";

        return aAcceptsB && bAcceptsA;
    }

    /// <summary>
    /// Removes stale entries (older than 60 seconds) from the queue.
    /// </summary>
    private void CleanupStaleEntries(object? state)
    {
        var cutoff = DateTime.UtcNow.AddSeconds(-60);
        foreach (var kvp in _queue)
        {
            if (kvp.Value.JoinedAt < cutoff)
            {
                if (_queue.TryRemove(kvp.Key, out var staleEntry))
                {
                    staleEntry.MatchTcs.TrySetCanceled();
                    Interlocked.Decrement(ref _totalConnections);
                    _logger.LogInformation("Cleaned up stale queue entry: {SessionId}", kvp.Key);
                }
            }
        }
    }

    public void Dispose()
    {
        _cleanupTimer.Dispose();
    }
}
