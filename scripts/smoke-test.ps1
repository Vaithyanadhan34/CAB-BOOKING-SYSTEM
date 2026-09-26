param(
    [string]$BaseUrl = 'http://localhost:8080'
)

$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'

function Invoke-SmokeRequest {
    param(
        [Parameter(Mandatory)] [string] $Method,
        [Parameter(Mandatory)] [string] $Url,
        [Microsoft.PowerShell.Commands.WebRequestSession] $Session,
        [hashtable] $Body
    )

    try {
        $params = @{
            Uri            = $Url
            Method         = $Method
            UseBasicParsing = $true
            ErrorAction     = 'Stop'
        }
        if ($Session) {
            $params.WebSession = $Session
        }
        if ($Body) {
            $params.Body = $Body
        }
        $response = Invoke-WebRequest @params
        return [pscustomobject]@{
            Status  = [int]$response.StatusCode
            Content = [string]$response.Content
        }
    } catch {
        $status = 0
        $content = ''
        if ($_.Exception.Response) {
            $status = [int]$_.Exception.Response.StatusCode
            try {
                $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
                $content = $reader.ReadToEnd()
                $reader.Close()
            } catch {
                $content = ''
            }
        }
        return [pscustomobject]@{
            Status  = $status
            Content = $content
        }
    }
}

function Test-Route {
    param(
        [Parameter(Mandatory)] [string] $Method,
        [Parameter(Mandatory)] [string] $Path,
        [Microsoft.PowerShell.Commands.WebRequestSession] $Session,
        [hashtable] $Body,
        [int[]] $ExpectedStatus,
        [string] $ExpectedContent
    )

    $response = Invoke-SmokeRequest -Method $Method -Url ("$BaseUrl$Path") -Session $Session -Body $Body
    $status = $response.Status
    $content = $response.Content
    $pass = ($ExpectedStatus -contains $status) -and ($status -lt 500) -and ($content -notmatch 'Oops, something went wrong')
    if ($ExpectedContent) {
        $pass = $pass -and ($content -match $ExpectedContent)
    }
    $result = if ($pass) { 'PASS' } else { 'FAIL' }
    Write-Host "$Path, $status, $result"
    return [pscustomobject]@{ Path = $Path; Status = $status; Result = $result; Content = $content }
}

function Get-FirstRideId {
    param([string]$Html)
    $match = [regex]::Match($Html, '<tr>\s*<td>(\d+)</td>')
    if ($match.Success) {
        return [int]$match.Groups[1].Value
    }
    return $null
}

$summary = @()

$guestSession = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$userSession = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$driverSession = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$adminSession = New-Object Microsoft.PowerShell.Commands.WebRequestSession

$summary += Test-Route -Method GET -Path '/' -Session $guestSession -ExpectedStatus @(200)
$summary += Test-Route -Method GET -Path '/help' -Session $guestSession -ExpectedStatus @(200)
$summary += Test-Route -Method GET -Path '/register' -Session $guestSession -ExpectedStatus @(200)
$summary += Test-Route -Method GET -Path '/user_login' -Session $guestSession -ExpectedStatus @(200)
$summary += Test-Route -Method GET -Path '/driver_login' -Session $guestSession -ExpectedStatus @(200)
$summary += Test-Route -Method GET -Path '/admin_login' -Session $guestSession -ExpectedStatus @(200)
$summary += Test-Route -Method GET -Path '/css/glass.css' -Session $guestSession -ExpectedStatus @(200)
$summary += Test-Route -Method GET -Path '/js/app.js' -Session $guestSession -ExpectedStatus @(200)

$summary += Test-Route -Method GET -Path '/user_dashboard' -Session $guestSession -ExpectedStatus @(200) -ExpectedContent 'User Login'
$summary += Test-Route -Method GET -Path '/user_history' -Session $guestSession -ExpectedStatus @(200) -ExpectedContent 'User Login'
$summary += Test-Route -Method GET -Path '/driver_dashboard' -Session $guestSession -ExpectedStatus @(200) -ExpectedContent 'Driver Login'
$summary += Test-Route -Method GET -Path '/driver_history' -Session $guestSession -ExpectedStatus @(200) -ExpectedContent 'Driver Login'
$summary += Test-Route -Method GET -Path '/admin_dashboard' -Session $guestSession -ExpectedStatus @(200) -ExpectedContent 'Admin Login'

$timestamp = Get-Date -Format 'yyyyMMddHHmmss'
$userEmail = "smoke.$timestamp@example.com"
$userPhone = '9000000000'
$summary += Test-Route -Method POST -Path '/register' -Session $guestSession -Body @{ name = 'Smoke User'; email = $userEmail; password = 'Password123!'; phone = $userPhone } -ExpectedStatus @(200,302)

Invoke-SmokeRequest -Method GET -Url "$BaseUrl/user_login" -Session $userSession | Out-Null
$summary += Test-Route -Method POST -Path '/user_login' -Session $userSession -Body @{ email = $userEmail; password = 'Password123!' } -ExpectedStatus @(200,302)
$summary += Test-Route -Method GET -Path '/user_dashboard' -Session $userSession -ExpectedStatus @(200)
$summary += Test-Route -Method GET -Path '/user_history' -Session $userSession -ExpectedStatus @(200)

$rideTime1 = (Get-Date).AddHours(2).ToString('yyyy-MM-ddTHH:mm')
$summary += Test-Route -Method POST -Path '/user_dashboard' -Session $userSession -Body @{ pickup = 'Central Bus Stand'; time = $rideTime1 } -ExpectedStatus @(200,302)
$history1 = Invoke-SmokeRequest -Method GET -Url "$BaseUrl/user_history" -Session $userSession
$ride1Id = Get-FirstRideId -Html $history1.Content

Invoke-SmokeRequest -Method GET -Url "$BaseUrl/driver_login" -Session $driverSession | Out-Null
$summary += Test-Route -Method POST -Path '/driver_login' -Session $driverSession -Body @{ phone = '7777000001' } -ExpectedStatus @(200,302)
$summary += Test-Route -Method GET -Path '/driver_dashboard' -Session $driverSession -ExpectedStatus @(200)
$summary += Test-Route -Method GET -Path '/driver_history' -Session $driverSession -ExpectedStatus @(200)

if ($ride1Id) {
    $summary += Test-Route -Method POST -Path '/driver_dashboard' -Session $driverSession -Body @{ assign = $ride1Id } -ExpectedStatus @(200,302)
    $summary += Test-Route -Method POST -Path "/user_complete/$ride1Id" -Session $userSession -ExpectedStatus @(200,302)
}

$rideTime2 = (Get-Date).AddHours(3).ToString('yyyy-MM-ddTHH:mm')
$summary += Test-Route -Method POST -Path '/user_dashboard' -Session $userSession -Body @{ pickup = 'Chathiram Bus Stand'; time = $rideTime2 } -ExpectedStatus @(200,302)
$history2 = Invoke-SmokeRequest -Method GET -Url "$BaseUrl/user_history" -Session $userSession
$ride2Id = Get-FirstRideId -Html $history2.Content
if ($ride2Id) {
    $summary += Test-Route -Method POST -Path "/user_cancel/$ride2Id" -Session $userSession -ExpectedStatus @(200,302)
}

$rideTime3 = (Get-Date).AddHours(4).ToString('yyyy-MM-ddTHH:mm')
$summary += Test-Route -Method POST -Path '/user_dashboard' -Session $userSession -Body @{ pickup = 'Srirangam'; time = $rideTime3 } -ExpectedStatus @(200,302)
$history3 = Invoke-SmokeRequest -Method GET -Url "$BaseUrl/user_history" -Session $userSession
$ride3Id = Get-FirstRideId -Html $history3.Content
if ($ride3Id) {
    $summary += Test-Route -Method POST -Path '/driver_dashboard' -Session $driverSession -Body @{ assign = $ride3Id } -ExpectedStatus @(200,302)
    $summary += Test-Route -Method POST -Path "/user_cancel/$ride3Id" -Session $userSession -ExpectedStatus @(200,302)
}

$rideTime4 = (Get-Date).AddHours(5).ToString('yyyy-MM-ddTHH:mm')
$summary += Test-Route -Method POST -Path '/user_dashboard' -Session $userSession -Body @{ pickup = 'TVS Tollgate'; time = $rideTime4 } -ExpectedStatus @(200,302)
$history4 = Invoke-SmokeRequest -Method GET -Url "$BaseUrl/user_history" -Session $userSession
$ride4Id = Get-FirstRideId -Html $history4.Content
if ($ride4Id) {
    $summary += Test-Route -Method POST -Path '/driver_dashboard' -Session $driverSession -Body @{ assign = $ride4Id } -ExpectedStatus @(200,302)
    $summary += Test-Route -Method POST -Path '/driver_dashboard' -Session $driverSession -Body @{ complete = $ride4Id } -ExpectedStatus @(200,302)
}

Invoke-SmokeRequest -Method GET -Url "$BaseUrl/admin_login" -Session $adminSession | Out-Null
$summary += Test-Route -Method POST -Path '/admin_login' -Session $adminSession -Body @{ username = 'admin'; password = 'admin@123' } -ExpectedStatus @(200,302)
$summary += Test-Route -Method GET -Path '/admin_dashboard' -Session $adminSession -ExpectedStatus @(200)
$summary += Test-Route -Method POST -Path '/admin_dashboard' -Session $adminSession -Body @{ update_user = '1'; u_id = 1; u_name = 'Updated Name'; u_email = $userEmail; u_phone = $userPhone } -ExpectedStatus @(200,302)
$summary += Test-Route -Method POST -Path '/admin_dashboard' -Session $adminSession -Body @{ add_driver = '1'; name = 'New Driver'; phone = '7777000001'; location = 'Central Bus Stand' } -ExpectedStatus @(200,302)
$summary += Test-Route -Method GET -Path '/logout' -Session $adminSession -ExpectedStatus @(200,302)
$summary += Test-Route -Method GET -Path '/user_logout' -Session $userSession -ExpectedStatus @(200,302)
$summary += Test-Route -Method GET -Path '/driver_logout' -Session $driverSession -ExpectedStatus @(200,302)

$summary += Test-Route -Method GET -Path '/does-not-exist' -Session $guestSession -ExpectedStatus @(404)
$summary += Test-Route -Method POST -Path '/register' -Session $guestSession -Body @{ name = ''; email = 'bad'; password = ''; phone = '1' } -ExpectedStatus @(200,302)

$failCount = ($summary | Where-Object { $_.Result -eq 'FAIL' }).Count
Write-Host "Failures: $failCount"
if ($failCount -gt 0) {
    exit 1
}
