param(
	[string]$ContainerName = "museo-postgres",
	[string]$Username = "museo"
)

$ErrorActionPreference = "Stop"
$databaseNames = @("museo_db", "catalogo_db", "usuarios_db")

if ($Username -notmatch "^[A-Za-z_][A-Za-z0-9_]*$") {
	throw "El nombre del rol PostgreSQL contiene caracteres no permitidos."
}

foreach ($database in $databaseNames) {
	$exists = & docker exec $ContainerName psql -U $Username -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname = '$database';"
	if ($LASTEXITCODE -ne 0) {
		throw "No se pudo consultar PostgreSQL en el contenedor '$ContainerName'."
	}

	if (($exists -join "").Trim() -eq "1") {
		Write-Output "La base '$database' ya existe."
		continue
	}

	& docker exec $ContainerName psql -U $Username -d postgres -c "CREATE DATABASE $database OWNER $Username;"
	if ($LASTEXITCODE -ne 0) {
		throw "No se pudo crear la base '$database'."
	}
	Write-Output "Base '$database' creada."
}
