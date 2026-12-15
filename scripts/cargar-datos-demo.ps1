<#
autor: Alexis Jair Patiño Cisneros
fecha: 14/12/2026
descripción: Carga datos de demostración en SATEE (técnicos, repuestos y órdenes de trabajo)
             usando la API REST, así se respetan las mismas reglas de negocio que la app.

Uso:
    .\cargar-datos-demo.ps1
    .\cargar-datos-demo.ps1 -Api "http://localhost:8080/satee_backend-1.0-SNAPSHOT/api"

Se puede ejecutar más de una vez: no repite técnicos, repuestos ni órdenes que ya existan.
#>
param(
    [string]$Api = "https://satee-backend.onrender.com/satee_backend-1.0-SNAPSHOT/api",
    [string]$Usuario = "daniel",
    # Opcional: si no se indica, se pide por teclado sin mostrarla
    [string]$Clave
)

$ErrorActionPreference = "Stop"
$PasswordTecnicos = "tecnico123"

function Invocar([string]$Metodo, [string]$Ruta, $Cuerpo = $null) {
    $parametros = @{ Method = $Metodo; Uri = "$Api$Ruta"; Headers = $script:Cabeceras; TimeoutSec = 120 }
    if ($null -ne $Cuerpo) {
        # Se envía en UTF-8 para que las tildes lleguen bien también en Windows PowerShell 5.1
        $parametros.Body = [Text.Encoding]::UTF8.GetBytes(($Cuerpo | ConvertTo-Json -Depth 5))
        $parametros.ContentType = "application/json; charset=utf-8"
    }
    try {
        # La respuesta se decodifica a mano en UTF-8: el servidor no indica el charset y
        # Windows PowerShell 5.1 la leería como Latin-1, dañando las tildes ("AndrÃ©s").
        $respuesta = Invoke-WebRequest @parametros -UseBasicParsing
        $texto = [Text.Encoding]::UTF8.GetString($respuesta.RawContentStream.ToArray())
        if ([string]::IsNullOrWhiteSpace($texto)) { return $null }
        return $texto | ConvertFrom-Json
    } catch {
        $detalle = $_.ErrorDetails.Message
        throw "Error en $Metodo $Ruta : $($_.Exception.Message) $detalle"
    }
}

# Devuelve siempre una lista plana (PowerShell 7 entrega los arreglos JSON como un solo objeto)
function Listar([string]$Ruta) {
    $respuesta = Invocar GET $Ruta
    return @(foreach ($elemento in @($respuesta)) { $elemento })
}

# ------------------------------------------------------------------ 1. Iniciar sesión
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
Write-Host "Sesión iniciada como $($sesion.username)." -ForegroundColor Green

# ------------------------------------------------------------------ 2. Técnicos
$tecnicos = @(
    @{ nombres = "Kevin Alexander"; apellidos = "Andrango Pilataxi"; cedula = "1722601810"; telefono = "0987456123"
       username = "kevin"; correo = "kevin.andrango@satee.com"; sucursal = "Sucursal Principal"
       diasTrabajo = "Lunes a Viernes"; horasTrabajo = "08:00 - 17:00" },
    @{ nombres = "Mateo Sebastián"; apellidos = "Chiluisa Toapanta"; cedula = "1729083012"; telefono = "0991237845"
       username = "mateo"; correo = "mateo.chiluisa@satee.com"; sucursal = "Sucursal Mercado"
       diasTrabajo = "Martes a Sábado"; horasTrabajo = "09:00 - 18:00" }
)
$existentes = Listar "/usuarios" | ForEach-Object { $_.username }
foreach ($t in $tecnicos) {
    if ($existentes -contains $t.username) { Write-Host "  Técnico $($t.username) ya existe." ; continue }
    $t.password = $PasswordTecnicos
    $t.rol = "TECNICO"
    Invocar POST "/usuarios" $t | Out-Null
    Write-Host "  Técnico $($t.username) registrado." -ForegroundColor Green
}

# ------------------------------------------------------------------ 3. Repuestos
$repuestos = @(
    @{ nombreRepuesto = "Pantalla Samsung A54 (OLED)";      proveedor = "TecnoParts Quito";     precioProveedor = 38;  precioPublico = 55;  stock = 5 },
    @{ nombreRepuesto = "Batería HP 15-dy (41 Wh)";         proveedor = "Importadora Andina";   precioProveedor = 22;  precioPublico = 35;  stock = 6 },
    @{ nombreRepuesto = "Disco SSD Kingston 480 GB";         proveedor = "Computron";            precioProveedor = 28;  precioPublico = 42;  stock = 8 },
    @{ nombreRepuesto = "Memoria RAM DDR4 8 GB";             proveedor = "Computron";            precioProveedor = 18;  precioPublico = 29;  stock = 10 },
    @{ nombreRepuesto = "Teclado Lenovo IdeaPad 3";          proveedor = "TecnoParts Quito";     precioProveedor = 15;  precioPublico = 26;  stock = 3 },
    @{ nombreRepuesto = "Cargador universal laptop 65 W";    proveedor = "Importadora Andina";   precioProveedor = 12;  precioPublico = 22;  stock = 7 },
    @{ nombreRepuesto = "Rodillo de arrastre Epson L3250";   proveedor = "Repuestos Machachi";   precioProveedor = 6;   precioPublico = 12;  stock = 4 },
    @{ nombreRepuesto = "Fuente de poder TV LG 43 pulgadas"; proveedor = "ElectroSur";           precioProveedor = 28;  precioPublico = 45;  stock = 2 },
    @{ nombreRepuesto = "Pasta térmica Arctic MX-4";         proveedor = "Computron";            precioProveedor = 5;   precioPublico = 10;  stock = 15 },
    @{ nombreRepuesto = "Energizador cerca eléctrica 2 J";   proveedor = "Seguridad Total";      precioProveedor = 85;  precioPublico = 130; stock = 3 },
    @{ nombreRepuesto = "Alambre de cerca galvanizado 500 m"; proveedor = "Seguridad Total";     precioProveedor = 30;  precioPublico = 48;  stock = 6 },
    @{ nombreRepuesto = "Conector de carga USB-C";           proveedor = "TecnoParts Quito";     precioProveedor = 3;   precioPublico = 8;   stock = 0 }
)
$inventario = Listar "/inventario"
foreach ($r in $repuestos) {
    if ($inventario | Where-Object { $_.nombreRepuesto -eq $r.nombreRepuesto }) { Write-Host "  Repuesto '$($r.nombreRepuesto)' ya existe."; continue }
    Invocar POST "/inventario" $r | Out-Null
    Write-Host "  Repuesto '$($r.nombreRepuesto)' registrado." -ForegroundColor Green
}
$inventario = Listar "/inventario"
function IdRepuesto([string]$Nombre) { ($inventario | Where-Object { $_.nombreRepuesto -eq $Nombre } | Select-Object -First 1).id }

# ------------------------------------------------------------------ 4. Órdenes de trabajo
# estado final: INGRESADO, EN REPARACION, REPARADO o ENTREGADO. manoObra en USD.
$ordenes = @(
    @{ e = @{ nombresCliente = "María José"; apellidosCliente = "Guamán Simbaña"; cedulaCliente = "1736131861"; telefonoCliente = "0984512367"
              tipoEquipo = "Laptop"; marca = "HP"; modelo = "15-dy2021"; serie = "5CD1234XYZ"; problemaReportado = "No enciende, se apagó durante una actualización."; tecnicoAsignado = "kevin" }
       estado = "INGRESADO" },
    @{ e = @{ nombresCliente = "Luis Fernando"; apellidosCliente = "Toapanta Quispe"; cedulaCliente = "1709139099"; telefonoCliente = "0998765432"
              tipoEquipo = "Celular"; marca = "Samsung"; modelo = "Galaxy A54"; serie = "R58T12345"; problemaReportado = "Pantalla rota tras una caída, el táctil no responde."; tecnicoAsignado = "kevin" }
       estado = "EN REPARACION"; detalle = "Se desarma el equipo; la pantalla OLED está fracturada. Se espera confirmación del cliente."; manoObra = 20 },
    @{ e = @{ nombresCliente = "Ana Lucía"; apellidosCliente = "Chicaiza Llumiquinga"; cedulaCliente = "1746030822"; telefonoCliente = "0987001122"
              tipoEquipo = "Impresora"; marca = "Epson"; modelo = "EcoTank L3250"; serie = "X5NZ004512"; problemaReportado = "No jala el papel y marca error de atasco."; tecnicoAsignado = "mateo" }
       estado = "REPARADO"; detalle = "Se reemplaza el rodillo de arrastre y se limpian los cabezales. Pruebas de impresión correctas."; manoObra = 15
       repuesto = "Rodillo de arrastre Epson L3250"; cantidad = 1 },
    @{ e = @{ nombresCliente = "Pedro Andrés"; apellidosCliente = "Quishpe Cañar"; cedulaCliente = "1726281940"; telefonoCliente = "0995566778"
              tipoEquipo = "Televisor"; marca = "LG"; modelo = "43UQ7500"; serie = "204MXAB1234"; problemaReportado = "Tiene sonido pero no muestra imagen."; tecnicoAsignado = "kevin" }
       estado = "REPARADO"; detalle = "Fuente de poder con capacitores inflados. Se reemplaza la fuente completa."; manoObra = 25
       repuesto = "Fuente de poder TV LG 43 pulgadas"; cantidad = 1 },
    @{ e = @{ nombresCliente = "Gabriela Estefanía"; apellidosCliente = "Morales Pazmiño"; cedulaCliente = "1742199357"; telefonoCliente = "0983344556"
              tipoEquipo = "Laptop"; marca = "Lenovo"; modelo = "IdeaPad 3 15ITL6"; serie = "PF3ABC12"; problemaReportado = "Muy lenta al iniciar, demora varios minutos."; tecnicoAsignado = "mateo" }
       estado = "ENTREGADO"; detalle = "Disco mecánico con sectores dañados. Se instala SSD de 480 GB y se migra el sistema."; manoObra = 20
       repuesto = "Disco SSD Kingston 480 GB"; cantidad = 1 },
    @{ e = @{ nombresCliente = "Jorge Luis"; apellidosCliente = "Cevallos Vaca"; cedulaCliente = "1708190937"; telefonoCliente = "0992233445"
              tipoEquipo = "Laptop"; marca = "HP"; modelo = "Pavilion 14"; serie = "5CD9876ABC"; problemaReportado = "La batería dura menos de 20 minutos."; tecnicoAsignado = "daniel" }
       estado = "REPARADO"; detalle = "Batería degradada al 38 %. Se reemplaza y se calibra."; manoObra = 10
       repuesto = "Batería HP 15-dy (41 Wh)"; cantidad = 1 },
    @{ e = @{ nombresCliente = "Carmen Rosa"; apellidosCliente = "Tipán Guanoluisa"; cedulaCliente = "1738657970"; telefonoCliente = "0981122334"
              tipoEquipo = "Computadora de escritorio"; marca = "Dell"; modelo = "OptiPlex 3080"; serie = "7HJ8K93"; problemaReportado = "Se reinicia sola al abrir varios programas."; tecnicoAsignado = "mateo" }
       estado = "EN REPARACION"; detalle = "Temperatura del procesador sobre 90 °C. Se realiza limpieza y cambio de pasta térmica; en observación."; manoObra = 15
       repuesto = "Pasta térmica Arctic MX-4"; cantidad = 1 },
    @{ e = @{ nombresCliente = "Diego Alejandro"; apellidosCliente = "Herrera Almeida"; cedulaCliente = "1724323199"; telefonoCliente = "0996677889"
              tipoEquipo = "Celular"; marca = "Xiaomi"; modelo = "Redmi Note 12"; serie = "N/A"; problemaReportado = "No carga, el cable se mueve en el puerto."; tecnicoAsignado = "kevin" }
       estado = "INGRESADO" },
    @{ e = @{ nombresCliente = "Patricia Elizabeth"; apellidosCliente = "Ortiz Yánez"; cedulaCliente = "1728757491"; telefonoCliente = "0984455667"
              tipoEquipo = "Laptop"; marca = "Lenovo"; modelo = "IdeaPad 3 14ADA05"; serie = "PF2XYZ98"; problemaReportado = "Varias teclas no funcionan después de derramar café."; tecnicoAsignado = "daniel" }
       estado = "ENTREGADO"; detalle = "Se reemplaza el teclado completo y se limpia la placa con alcohol isopropílico."; manoObra = 18
       repuesto = "Teclado Lenovo IdeaPad 3"; cantidad = 1 }
)
# Instalación de cerca eléctrica (se registra ya como REPARADO, igual que en la app)
$instalacion = @{
    e = @{ nombresCliente = "Hacienda"; apellidosCliente = "San Isidro"; cedulaCliente = "1701862524"; telefonoCliente = "0985566771"
           tipoEquipo = "Cerco Eléctrico"; marca = "Instalación"; modelo = "Perímetro 120 m"; serie = "N/A"
           problemaReportado = "Requerimiento de instalación en domicilio."; descripcionReparacion = "Instalación de energizador y tendido de alambre en el perímetro de la propiedad."
           costoAproximado = 60; tecnicoAsignado = "daniel" }
    repuesto = "Energizador cerca eléctrica 2 J"; cantidad = 1
}

$equipos = Listar "/equipos"
function BuscarEquipo($Datos) {
    Listar "/equipos" | Where-Object { $_.cedulaCliente -eq $Datos.cedulaCliente -and $_.modelo -eq $Datos.modelo } | Select-Object -First 1
}

foreach ($o in $ordenes) {
    $nombre = "$($o.e.tipoEquipo) $($o.e.marca) de $($o.e.nombresCliente)"
    if ($equipos | Where-Object { $_.cedulaCliente -eq $o.e.cedulaCliente -and $_.modelo -eq $o.e.modelo }) { Write-Host "  Orden '$nombre' ya existe."; continue }

    Invocar POST "/equipos" $o.e | Out-Null
    $equipo = BuscarEquipo $o.e

    if ($o.estado -ne "INGRESADO") {
        $estadoDiagnostico = if ($o.estado -eq "ENTREGADO") { "REPARADO" } else { $o.estado }
        # El backend omite los campos vacíos en el JSON, por eso se agregan con Add-Member
        $equipo | Add-Member -NotePropertyName descripcionReparacion -NotePropertyValue $o.detalle -Force
        $equipo | Add-Member -NotePropertyName costoAproximado -NotePropertyValue $o.manoObra -Force
        $equipo | Add-Member -NotePropertyName estado -NotePropertyValue $estadoDiagnostico -Force
        $cuerpo = @{ equipo = $equipo }
        if ($o.repuesto) { $cuerpo.idRepuesto = IdRepuesto $o.repuesto; $cuerpo.cantidad = $o.cantidad }
        Invocar PUT "/equipos/$($equipo.id)/diagnostico" $cuerpo | Out-Null
    }
    if ($o.estado -eq "ENTREGADO") {
        Invocar PUT "/facturacion/$($equipo.id)/entregar" | Out-Null
    }
    Write-Host "  Orden #$($equipo.id) '$nombre' -> $($o.estado)" -ForegroundColor Green
}

if ($equipos | Where-Object { $_.cedulaCliente -eq $instalacion.e.cedulaCliente }) {
    Write-Host "  La instalación de cerca ya existe."
} else {
    Invocar POST "/equipos/instalacion" @{ equipo = $instalacion.e; idRepuesto = (IdRepuesto $instalacion.repuesto); cantidad = $instalacion.cantidad } | Out-Null
    Write-Host "  Instalación de cerca eléctrica registrada." -ForegroundColor Green
}

Write-Host ""
Write-Host "Datos de demostración cargados." -ForegroundColor Cyan
Write-Host "Técnicos de prueba: kevin / $PasswordTecnicos  y  mateo / $PasswordTecnicos"
