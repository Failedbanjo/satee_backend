<#
autor: Alexis Jair Patiño Cisneros
fecha: 14/12/2026
descripción: Repara las tildes y eñes dañadas ("AndrÃ©s" -> "Andrés") en las órdenes de trabajo
             cargadas con una versión anterior de cargar-datos-demo.ps1 en Windows PowerShell 5.1.
             Solo modifica las órdenes que tienen texto dañado; las demás no se tocan.

Uso:
    .\reparar-tildes-demo.ps1
    .\reparar-tildes-demo.ps1 -Api "http://localhost:8080/satee_backend-1.0-SNAPSHOT/api"
#>
param(
    [string]$Api = "https://satee-backend.onrender.com/satee_backend-1.0-SNAPSHOT/api",
    [string]$Usuario = "daniel",
    # Opcional: si no se indica, se pide por teclado sin mostrarla
    [string]$Clave
)

$ErrorActionPreference = "Stop"

function Invocar([string]$Metodo, [string]$Ruta, $Cuerpo = $null) {
    $parametros = @{ Method = $Metodo; Uri = "$Api$Ruta"; Headers = $script:Cabeceras; TimeoutSec = 120 }
    if ($null -ne $Cuerpo) {
        $parametros.Body = [Text.Encoding]::UTF8.GetBytes(($Cuerpo | ConvertTo-Json -Depth 5))
        $parametros.ContentType = "application/json; charset=utf-8"
    }
    try {
        # Se decodifica en UTF-8 a mano: el servidor no indica el charset de la respuesta
        $respuesta = Invoke-WebRequest @parametros -UseBasicParsing
        $texto = [Text.Encoding]::UTF8.GetString($respuesta.RawContentStream.ToArray())
        if ([string]::IsNullOrWhiteSpace($texto)) { return $null }
        return $texto | ConvertFrom-Json
    } catch {
        $detalle = $_.ErrorDetails.Message
        throw "Error en $Metodo $Ruta : $($_.Exception.Message) $detalle"
    }
}

$latin1 = [Text.Encoding]::GetEncoding(28591)
# Deshace la lectura en Latin-1 de un texto UTF-8. Devuelve el texto original si no estaba dañado.
function Reparar([string]$Texto) {
    if ($Texto -notmatch '[ÃÂ]') { return $Texto }
    $reparado = [Text.Encoding]::UTF8.GetString($latin1.GetBytes($Texto))
    if ($reparado.Contains([char]0xFFFD)) { return $Texto }   # no era UTF-8 dañado: se deja igual
    return $reparado
}

Write-Host "Conectando con $Api (si el servidor estaba dormido puede tardar hasta un minuto)..." -ForegroundColor Cyan
$clave = $Clave
if (-not $clave) {
    $claveSegura = Read-Host "Contraseña de $Usuario" -AsSecureString
    $clave = [Runtime.InteropServices.Marshal]::PtrToStringBSTR([Runtime.InteropServices.Marshal]::SecureStringToBSTR($claveSegura))
}
$script:Cabeceras = @{}
$sesion = Invocar POST "/auth/login" @{ username = $Usuario; password = $clave }
if ($sesion.rol -ne "PROPIETARIO") { throw "Debe ingresar con la cuenta del propietario." }
$script:Cabeceras = @{ Authorization = "Bearer $($sesion.token)" }

$equipos = @(foreach ($e in @(Invocar GET "/equipos")) { $e })
$corregidas = 0
foreach ($equipo in $equipos) {
    $cambios = @()
    foreach ($campo in $equipo.PSObject.Properties) {
        if ($campo.Value -is [string]) {
            $nuevo = Reparar $campo.Value
            if ($nuevo -ne $campo.Value) {
                $cambios += "$($campo.Value) -> $nuevo"
                $campo.Value = $nuevo
            }
        }
    }
    if ($cambios.Count -gt 0) {
        # Sin repuesto: el backend solo guarda el texto corregido, no toca stock ni costos
        Invocar PUT "/equipos/$($equipo.id)/diagnostico" @{ equipo = $equipo } | Out-Null
        $corregidas++
        Write-Host "  Orden #$($equipo.id):" -ForegroundColor Green
        $cambios | ForEach-Object { Write-Host "    $_" }
    }
}

Write-Host ""
if ($corregidas -eq 0) {
    Write-Host "No había órdenes con tildes dañadas." -ForegroundColor Cyan
} else {
    Write-Host "Órdenes corregidas: $corregidas" -ForegroundColor Cyan
}
