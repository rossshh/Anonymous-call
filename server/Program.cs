using AnonymousServer.Services;

var builder = WebApplication.CreateBuilder(args);

// Add services to the container
builder.Services.AddControllers();

// Register our services
builder.Services.AddSingleton<LiveKitTokenService>();
builder.Services.AddSingleton<MatchmakingService>();

// Configure CORS to allow Android app connections
builder.Services.AddCors(options =>
{
    options.AddDefaultPolicy(policy =>
    {
        policy.AllowAnyOrigin()
              .AllowAnyMethod()
              .AllowAnyHeader();
    });
});

// Configure JSON serialization to use camelCase (matches Android Gson)
builder.Services.AddControllers()
    .AddJsonOptions(options =>
    {
        options.JsonSerializerOptions.PropertyNamingPolicy = System.Text.Json.JsonNamingPolicy.CamelCase;
    });

var app = builder.Build();

// Configure the HTTP request pipeline
app.UseCors();

app.MapControllers();

// Print startup info
var urls = app.Urls.Any() ? string.Join(", ", app.Urls) : "http://localhost:5000";
app.Logger.LogInformation("==============================================");
app.Logger.LogInformation("  Anonymous Matchmaking Server");
app.Logger.LogInformation("  Listening on: {Urls}", urls);
app.Logger.LogInformation("==============================================");

app.Run();
