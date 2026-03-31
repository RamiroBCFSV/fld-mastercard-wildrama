$ErrorActionPreference = 'Stop'
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

function PercentEncode([string]$value) {
    return [System.Uri]::EscapeDataString($value).Replace('%7E', '~')
}

function Get-OAuthHeader {
    param(
        [string]$Method,
        [string]$Uri,
        [System.Security.Cryptography.X509Certificates.X509Certificate2]$Cert,
        [string]$ConsumerKey
    )

    $uriObj = [System.Uri]$Uri
    $nonce = [Guid]::NewGuid().ToString('N')
    $timestamp = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds().ToString()

    $params = @(
        @('oauth_consumer_key', $ConsumerKey),
        @('oauth_nonce', $nonce),
        @('oauth_signature_method', 'RSA-SHA256'),
        @('oauth_timestamp', $timestamp),
        @('oauth_version', '1.0')
    )

    if ($uriObj.Query) {
        $query = $uriObj.Query.TrimStart('?')
        foreach ($kv in $query -split '&') {
            if ([string]::IsNullOrWhiteSpace($kv)) { continue }
            $split = $kv -split '=', 2
            $key = $split[0]
            $value = if ($split.Length -gt 1) { $split[1] } else { '' }
            $params += ,@($key, $value)
        }
    }

    $sorted = $params | Sort-Object @{Expression = { PercentEncode $_[0] }}, @{Expression = { PercentEncode $_[1] }}
    $normalized = ($sorted | ForEach-Object { "$(PercentEncode $_[0])=$(PercentEncode $_[1])" }) -join '&'

    $defaultPort = if ($uriObj.Scheme -eq 'https') { 443 } else { 80 }
    $baseUri = "$($uriObj.Scheme)://$($uriObj.Host)"
    if (($uriObj.Port -ne -1) -and ($uriObj.Port -ne $defaultPort)) {
        $baseUri += ":$($uriObj.Port)"
    }
    $baseUri += $uriObj.AbsolutePath

    $baseString = "$($Method.ToUpper())&$(PercentEncode $baseUri)&$(PercentEncode $normalized)"

    $rsa = $Cert.PrivateKey
    if (-not $rsa) {
        throw 'No se pudo obtener la private key desde el PKCS#12'
    }

    $data = [System.Text.Encoding]::UTF8.GetBytes($baseString)
    $sigBytes = $rsa.SignData($data, [System.Security.Cryptography.CryptoConfig]::MapNameToOID('SHA256'))
    $signature = [Convert]::ToBase64String($sigBytes)

    return 'OAuth '
        + 'oauth_consumer_key="' + (PercentEncode $ConsumerKey) + '", '
        + 'oauth_nonce="' + (PercentEncode $nonce) + '", '
        + 'oauth_signature_method="RSA-SHA256", '
        + 'oauth_timestamp="' + $timestamp + '", '
        + 'oauth_version="1.0", '
        + 'oauth_signature="' + (PercentEncode $signature) + '"'
}

$workspace = Split-Path -Parent $MyInvocation.MyCommand.Path
$p12Path = Join-Path $workspace 'oauthCredentials\wildrama-fsv-sandbox.p12'
$cert = New-Object System.Security.Cryptography.X509Certificates.X509Certificate2(
    $p12Path,
    '40Ra189mi896ro',
    [System.Security.Cryptography.X509Certificates.X509KeyStorageFlags]::Exportable
)

$consumerKey = 'sag78i19PKjGtKhxpKyiSc_JB3oiSBju0cVZZs-Z32c09af4!d3456a9e56394618a17aee615b5b176f0000000000000000'
$uri = 'https://sandbox.api.mastercard.com/fld/confirmed-frauds/fraud-statuses/icas/1076?ref_id=ecb2d942-eabd-42b6-87fd-69c19692bdc6'
$auth = Get-OAuthHeader -Method 'GET' -Uri $uri -Cert $cert -ConsumerKey $consumerKey

try {
    $response = Invoke-WebRequest -Uri $uri -Method GET -Headers @{ Authorization = $auth; Accept = 'application/json' } -UseBasicParsing
    Write-Output ("HTTP {0}" -f [int]$response.StatusCode)
    Write-Output $response.Content
} catch {
    if ($_.Exception.Response) {
        $resp = $_.Exception.Response
        $reader = New-Object System.IO.StreamReader($resp.GetResponseStream())
        try {
            $body = $reader.ReadToEnd()
        } finally {
            $reader.Close()
        }
        Write-Output ("HTTP {0}" -f [int]$resp.StatusCode)
        Write-Output $body
        exit 0
    }
    throw
}


