$ErrorActionPreference = "Stop"

# Opcion A: OAuth desde PEM PKCS#8 (si la tienes)
# $env:MC_OAUTH_PRIVATE_KEY_PEM = "C:\ruta\a\oauth-signing-key.pem"

# Opcion B: OAuth desde PKCS#12 (el archivo que te dio Mastercard)
$env:MC_OAUTH_PKCS12_PATH = "$PSScriptRoot\oauthCredentials\wildrama-fsv-sandbox.p12"
$env:MC_OAUTH_PKCS12_PASSWORD = "40Ra189mi896ro"
# $env:MC_OAUTH_PKCS12_ALIAS = "wildrama-fsv"

$env:MC_FLD_BASE_URL = "https://sandbox.api.mastercard.com/fld/confirmed-frauds"
$env:MC_CONSUMER_KEY = "sag78i19PKjGtKhxpKyiSc_JB3oiSBju0cVZZs-Z32c09af4!a4f3f02e365646468c228037242b8e690000000000000000"
$env:MC_CLIENT_ENCRYPTION_PUBLIC_PEM = "$PSScriptRoot\confirmed-fraud-apiClientEnc1773772032437.pem"
$env:MC_CLIENT_ENCRYPTION_FINGERPRINT = "3b0ef128071b009c950f1e3774734a98fda9ea53a3221c63ee6117b0e8214cf8"
$env:MC_ENCRYPT_REQUESTS = "true"
$env:MC_DECRYPT_RESPONSES = "false"
$env:MC_TIMEOUT_SECONDS = "30"
$env:MAVEN_OPTS = "-Djavax.net.ssl.trustStoreType=WINDOWS-ROOT $env:MAVEN_OPTS".Trim()

$mavenCmd = if (Get-Command mvn -ErrorAction SilentlyContinue) {
	"mvn"
} elseif (Test-Path "$PSScriptRoot\.tools\apache-maven-3.9.9\bin\mvn.cmd") {
	"$PSScriptRoot\.tools\apache-maven-3.9.9\bin\mvn.cmd"
} else {
	throw "No se encontro Maven. Usa el Maven local en .tools o instala mvn en PATH."
}

# Prueba simple y legible: endpoint de status (sin body JWE). Puedes pasar ICA/ref_id/acn manualmente.
& $mavenCmd exec:java -Dexec.args="status 1076 ecb2d942-eabd-42b6-87fd-69c19692bdc6"

