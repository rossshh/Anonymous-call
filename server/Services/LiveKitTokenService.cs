using Livekit.Server.Sdk.Dotnet;

namespace AnonymousServer.Services;

public class LiveKitTokenService
{
    private readonly string _apiKey;
    private readonly string _apiSecret;
    private readonly string _livekitHost;

    public LiveKitTokenService(IConfiguration configuration)
    {
        _apiKey = configuration["LiveKit:ApiKey"] ?? throw new InvalidOperationException("LiveKit:ApiKey not configured");
        _apiSecret = configuration["LiveKit:ApiSecret"] ?? throw new InvalidOperationException("LiveKit:ApiSecret not configured");
        _livekitHost = configuration["LiveKit:Host"] ?? "wss://localhost:7880";
    }

    /// <summary>
    /// Generates a LiveKit JWT access token for a participant to join a room.
    /// </summary>
    public string GenerateToken(string roomName, string participantIdentity, string participantName)
    {
        var token = new AccessToken(_apiKey, _apiSecret)
            .WithIdentity(participantIdentity)
            .WithName(participantName)
            .WithGrants(new VideoGrants
            {
                RoomJoin = true,
                Room = roomName,
                CanPublish = true,
                CanSubscribe = true,
                CanPublishData = true
            })
            .WithTtl(TimeSpan.FromHours(6));

        return token.ToJwt();
    }

    /// <summary>
    /// Generates a unique room name for a match.
    /// </summary>
    public string GenerateRoomName()
    {
        return $"anon-room-{Guid.NewGuid():N}";
    }

    /// <summary>
    /// Returns the LiveKit WebSocket URL for clients to connect to.
    /// </summary>
    public string GetLiveKitUrl()
    {
        return _livekitHost;
    }
}
