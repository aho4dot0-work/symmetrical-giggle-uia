$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8081'
Write-Host "Base URL: $base"

# health (non-fatal)
try { $h = Invoke-RestMethod -Uri "$base/actuator/health" -Method Get -TimeoutSec 10; Write-Host "HEALTH:" $h.status } catch { Write-Host "HEALTH FAILED (continuing):" $_ }

$guidA = [guid]::NewGuid().ToString()
$guidB = [guid]::NewGuid().ToString()
$userAEmail = "userA-$guidA@example.com"
$userBEmail = "userB-$guidB@example.com"
$password = 'P@ssw0rd!'
Write-Host "Registering users: $userAEmail, $userBEmail"

function PostJson($url, $body, $headers=$null) {
    $json = $body | ConvertTo-Json -Depth 10
    try {
        if ($headers) { return Invoke-RestMethod -Uri $url -Method Post -Body $json -ContentType 'application/json' -Headers $headers -TimeoutSec 20 }
        else { return Invoke-RestMethod -Uri $url -Method Post -Body $json -ContentType 'application/json' -TimeoutSec 20 }
    } catch {
        Write-Host "POST ERROR to $url"
        Write-Host $_.Exception.Message
        if ($_.Exception.Response) {
            try {
                $sr = New-Object System.IO.StreamReader ($_.Exception.Response.GetResponseStream())
                $body = $sr.ReadToEnd(); $sr.Close(); Write-Host "Response body:" $body
            } catch { Write-Host "Failed reading response body:" $_ }
        }
        throw $_
    }
}

# Register A
$regA = PostJson ("$base/api/v1/auth/register") @{ email = $userAEmail; password = $password; displayName = 'User A' }
Write-Host "Registered A id:" $regA.userAccountId
# Register B
$regB = PostJson ("$base/api/v1/auth/register") @{ email = $userBEmail; password = $password; displayName = 'User B' }
Write-Host "Registered B id:" $regB.userAccountId

# Login A
$loginA = PostJson ("$base/api/v1/auth/login") @{ email = $userAEmail; password = $password; deviceId='dev-a'; deviceInfo='smoke'; ip='127.0.0.1' }
$tokenA = $loginA.accessToken
$refreshA = $loginA.refreshToken
Write-Host "A access token length:" $tokenA.Length
# Login B
$loginB = PostJson ("$base/api/v1/auth/login") @{ email = $userBEmail; password = $password; deviceId='dev-b'; deviceInfo='smoke'; ip='127.0.0.1' }
$tokenB = $loginB.accessToken
Write-Host "B access token length:" $tokenB.Length

# Refresh A
$ref = PostJson ("$base/api/v1/auth/refresh") @{ refreshToken = $refreshA }
Write-Host "Refreshed A access token different:" ($ref.accessToken -ne $tokenA)

# Search user B by email using A token
$enc = [uri]::EscapeDataString($userBEmail)
$search = Invoke-RestMethod -Uri ("$base/api/v1/social/users/search?q=$enc&page=0&size=10") -Method Get -Headers @{Authorization = "Bearer $tokenA"} -TimeoutSec 20
Write-Host "Search items:" ($search.items.Count)
$userBId = $search.items[0].id
Write-Host "Found userB id:" $userBId

# Send friend request A -> B
$fr = PostJson ("$base/api/v1/social/friend-requests") @{ receiverId = $userBId; message = 'Hi from smoke' } @{ Authorization = "Bearer $tokenA" }
Write-Host "Friend request id:" $fr.id

# List incoming for B and accept
$incoming = Invoke-RestMethod -Uri ("$base/api/v1/social/friend-requests?direction=incoming&page=0&size=10") -Method Get -Headers @{ Authorization = "Bearer $tokenB" } -TimeoutSec 20
Write-Host "B incoming count:" ($incoming.items.Count)
$reqId = $incoming.items[0].id
Invoke-RestMethod -Uri ("$base/api/v1/social/friend-requests/$reqId/accept") -Method Post -Headers @{ Authorization = "Bearer $tokenB" } -TimeoutSec 20
Write-Host "Accepted friend request"

# Create group conversation
$group = PostJson ("$base/api/v1/communication/conversations/group") @{ name='Smoke Group'; description='smoke'; avatarUrl='http://example.com/a.png'; memberIds = @() } @{ Authorization = "Bearer $tokenA" }
$groupId = $group.id
Write-Host "Group conversation id:" $groupId

# Add B as member
Invoke-RestMethod -Uri ("$base/api/v1/communication/conversations/$groupId/members/$userBId") -Method Post -Headers @{ Authorization = "Bearer $tokenA" } -TimeoutSec 20
Write-Host "Added member B"

# Send message from A
$send = PostJson ("$base/api/v1/communication/conversations/$groupId/messages") @{ content = 'Hello from smoke'; clientMessageId = 'smoke-1' } @{ Authorization = "Bearer $tokenA" }
Write-Host "Sent message id:" $send.id

# Get messages as B
$messages = Invoke-RestMethod -Uri ("$base/api/v1/communication/conversations/$groupId/messages?page=0&size=20") -Method Get -Headers @{ Authorization = "Bearer $tokenB" } -TimeoutSec 20
Write-Host "Messages count:" ($messages.items.Count)

Write-Host 'SMOKE TEST COMPLETED SUCCESSFULLY'
