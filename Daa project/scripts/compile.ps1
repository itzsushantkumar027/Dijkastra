$ErrorActionPreference = "Stop"

if (!(Test-Path -Path out)) {
	New-Item -ItemType Directory -Path out | Out-Null
}

$srcFiles = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }

if ($srcFiles.Count -eq 0) {
	Write-Error "No .java files found under src"
}

javac -d out $srcFiles
Write-Host "Compilation succeeded. Classes in ./out"


